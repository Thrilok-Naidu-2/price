package com.marksandspencer.stacktest;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stacktest.configuration.ApplicationConfig;
import com.marksandspencer.stacktest.configuration.DatabaseConfig;
import com.marksandspencer.stacktest.configuration.MongoConfig;
import com.marksandspencer.stacktest.configuration.SecurityConfig;
import com.marksandspencer.stacktest.domain.PricePlaceholder;
import com.marksandspencer.stacktest.domain.WholesalePricePlaceholder;
import com.marksandspencer.stacktest.helper.HttpUtils;
import com.marksandspencer.stacktest.repository.PriceRepository;
import com.marksandspencer.stacktest.repository.WholesalePriceRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.stacktest.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stacktest.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stacktest.helper.FileUtils.serialize;
import static com.marksandspencer.stacktest.helper.JsonUtil.getJsonFromHttpResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the MQ -> Webservice API connection.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = { ApplicationConfig.class, SecurityConfig.class, MongoConfig.class, DatabaseConfig.class })
@DisplayName("Stack Test")
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String EXPECTED_WHOLESALE_RESULT_JSON_FILENAME = "expected_wholesale_result.json";

    private static final String MESSAGE_XML_FILENAME = "sample-price.xml";

    private static final String WHOLESALE_MESSAGE_XML_FILENAME = "sample-wholesale-price.xml";

    private static final String FIELD_ID = "productId";

    private static final String PATH_BASE = "/api/prices/v1/";

    private static final String PATH_BASE_WHOLESALE = "/api/prices/v1/wholesalePrice/";

    private static final String PATH_ID = "";

    private static final int POLLING_INTERVAL_MS = 1000;

    @Value("${wait.time}")
    private int waitTime;

    @Value("${mq.wholesalequeue}")
    private String wholesaleMqQueue;

    @Value("${mq.queue}")
    private String mqQueue;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private WholesalePriceRepository wholesaleRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedId;

    private Document document;

    private HttpResponse response;

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @AfterEach
    public void tearDown() {
        priceRepository.deleteById(expectedId);
        wholesaleRepository.deleteById(expectedId);
    }

    @Test
    @DisplayName("Should Get Price When Message Is Pushed To Mq")
    public void shouldGetPriceWhenMessageIsPushedToMq() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);
        assertExpectedNotInDatabase();
        sendToMq();
        pollRequests(PATH_ID + expectedId);
        assertResponseAsExpected();
    }

    @Test
    @DisplayName("Should Get Whole Sale Price When Message Is Pushed To Mq")
    public void shouldGetWholeSalePriceWhenMessageIsPushedToMq() throws Exception {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE_WHOLESALE;
        useXmlFromFile(WHOLESALE_MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_WHOLESALE_RESULT_JSON_FILENAME);
        assertExpectedNotInWholesaleDatabase();
        sendToWholeSaleMq();
        pollRequests(PATH_ID + expectedId + "/PRICELIST/88");
        assertResponseAsExpected();
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getProductId();
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void sendToMq() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate.setDefaultDestinationName(mqQueue);
        jmsTemplate.send(session -> session.createTextMessage(message));
    }

    private void sendToWholeSaleMq() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate.setDefaultDestinationName(wholesaleMqQueue);
        jmsTemplate.send(session -> session.createTextMessage(message));
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);
        System.out.println("Asleep");
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        System.out.println("Awake");
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private boolean isSuccessfulResponse() {
        return response != null && isResponseStatusSuccess();
    }

    private String getProductId() {
        return expected.get(FIELD_ID).asText();
    }

    private void sendRequest(final String path) throws AuthenticationException, IOException {
        response = httpUtils.sendRequest(baseApiPath + path);
    }

    private void assertExpectedNotInDatabase() {
        final PricePlaceholder price = priceRepository.findById(expectedId).orElse(null);
        assertNull(price);
    }

    private void assertExpectedNotInWholesaleDatabase() {
        final WholesalePricePlaceholder price = wholesaleRepository.findById(expectedId).orElse(null);
        assertNull(price);
    }

    private void assertResponseAsExpected() throws IOException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws IOException {
        final JsonNode json = getJsonFromHttpResponse(response);
        assertEquals(expected, json);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }
}

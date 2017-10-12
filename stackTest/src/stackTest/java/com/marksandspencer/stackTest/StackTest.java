package com.marksandspencer.stackTest;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stackTest.configuration.ApplicationConfig;
import com.marksandspencer.stackTest.configuration.MongoConfig;
import com.marksandspencer.stackTest.configuration.SecurityConfig;
import com.marksandspencer.stackTest.domain.PricePlaceholder;
import com.marksandspencer.stackTest.helper.HttpUtils;
import com.marksandspencer.stackTest.repository.PriceRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit4.SpringRunner;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.stackTest.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stackTest.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stackTest.helper.FileUtils.serialize;
import static com.marksandspencer.stackTest.helper.JsonUtil.getJsonFromHttpResponse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class})
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String MESSAGE_XML_FILENAME = "sample-price.xml";

    private static final String FIELD_ID = "productId";

    private static final String PATH_BASE = "/api/prices/v1/";

    private static final String PATH_ID = "";

    private static final int POLLING_INTERVAL_MS = 1000;

    @Value("${wait.time}")
    private int WAIT_TIME;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedId;

    private Document document;

    private HttpResponse response;

    @Before
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @After
    public void tearDown() {
        priceRepository.delete(expectedId);
    }

    @Test
    public void shouldGetPriceWhenMessageIsPushedToMQ() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ();
        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getProductId();
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void sendToMQ() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate.send(session -> session.createTextMessage(message));
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(WAIT_TIME, ChronoUnit.SECONDS);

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
        final PricePlaceholder price = priceRepository.findOne(expectedId);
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
        assertEquals(json, expected);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

}
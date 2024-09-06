package com.marksandspencer.stacktest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.stacktest.configuration.ApplicationConfig;
import com.marksandspencer.stacktest.domain.PricePlaceholder;
import com.marksandspencer.stacktest.domain.WholesalePricePlaceholder;
import com.marksandspencer.stacktest.domain.event.PriceEvent;
import com.marksandspencer.stacktest.helper.HttpUtils;
import com.marksandspencer.stacktest.repository.PriceRepository;
import com.marksandspencer.stacktest.repository.WholesalePriceRepository;
import com.marksandspencer.test.utils.stacktest.EventsOutputCheck;
import com.marksandspencer.test.utils.stacktest.KubePodStatusCheck;
import io.kubernetes.client.util.KubeConfig;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import java.io.FileReader;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import static com.marksandspencer.stacktest.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stacktest.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stacktest.helper.FileUtils.serialize;
import static com.marksandspencer.stacktest.helper.JsonUtil.getJsonFromHttpResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Tests for the Kafka -> Webservice API connection & Event-generator.
 */
@ExtendWith(SpringExtension.class)
@DirtiesContext
@SpringBootTest(classes = {ApplicationConfig.class})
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

    private static final String MESSAGE_ID = "000000020026058001";

    @Value("${wait.time}")
    private int waitTime;

    @Value("#{'${stackTest.deploymentNames}'.split(',')}")
    private static List<String> deploymentNames;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private WholesalePriceRepository wholesaleRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedId = "1234000000060121084006";

    private Document document;

    private HttpResponse response;

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static KubePodStatusCheck kubePodStatusCheck = new KubePodStatusCheck();

    private EventsOutputCheck eventsOutputCheck = new EventsOutputCheck();

    private static String namespace = "esi-dev";

    @Autowired
    public StackTest(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Autowired
    private Consumer<String, String> consumer;

    @Value("${spring.kafka.sourceTopic}")
    private String sourceTopic;

    @Value("${spring.kafka.wholesaleSourceTopic}")
    private String wholesalesourceTopic;

    @Value("${spring.kafka.destinationTopic}")
    private String destinationTopic;

    @Value("${spring.kafka.wholesaleDestinationTopic}")
    private String wholesaleDestinationTopic;

    @BeforeAll
    public static void setUpEnvVars() throws IOException, InterruptedException {
        //If you have java version lower than 11.0.8 comment the podStatusCheck() function to avoid SSL error at runtime in local
        kubePodStatusCheck.podStatusCheck(KubeConfig.loadKubeConfig(new FileReader(System.getenv("DEV_KUBE_CONFIG_PATH"))), deploymentNames, namespace);
    }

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
    public void shouldGetPriceWhenMessageIsPushedToKafka() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        putMessageToKafka();
        pollKafkaTopicAndAssertEventData(eventsOutputCheck.checkForEventOutput(consumer, destinationTopic, 5, 15000, true));
        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedPriceEvent) throws InterruptedException, IOException {
        assertNotNull(receivedPriceEvent.records(new TopicPartition(destinationTopic, 0)).get(0), "Product Event not sent");
        PriceEvent priceEventData = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(destinationTopic, 0)).get(0).value(), PriceEvent.class);
        assertEventData(priceEventData);
    }

    private void assertEventData(PriceEvent priceEventData) {
        assertNotNull(priceEventData.getData());
        assertEquals(expectedId, priceEventData.getData().getProductId());
    }

    private void putMessageToKafka() throws ExecutionException, InterruptedException, TransformerException {
        try {
            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(sourceTopic, 0, null, serialize(document));
            Future<SendResult<String, String>> record = kafkaTemplate.send(producerRecord);
            kafkaTemplate.flush();
        } catch (Exception exception) {
            throw exception;
        }
    }

    @Test
    public void shouldGetWholeSalePriceWhenMessageIsPushedToKafka() throws Exception {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE_WHOLESALE;
        useXmlFromFile(WHOLESALE_MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_WHOLESALE_RESULT_JSON_FILENAME);

        assertExpectedNotInWholesaleDatabase();

        putWholesaleMessageToKafka();
        pollKafkaTopicAndAssertEventDataForWholesale(eventsOutputCheck.checkForEventOutput(consumer, wholesaleDestinationTopic, 5, 15000, true));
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

    private void putWholesaleMessageToKafka() throws ExecutionException, InterruptedException, TransformerException {
        try {
            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(wholesalesourceTopic, 0, null, serialize(document));
            Future<SendResult<String, String>> record = kafkaTemplate.send(producerRecord);
            kafkaTemplate.flush();
        } catch (Exception exception) {
            throw exception;
        }
    }

    private void pollKafkaTopicAndAssertEventDataForWholesale(final ConsumerRecords<String, String> receivedPriceEvent) throws InterruptedException, IOException {
        assertNotNull(receivedPriceEvent.records(new TopicPartition(wholesaleDestinationTopic, 0)).get(0), "Product Event not sent");
        PriceEvent priceEventData = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(wholesaleDestinationTopic, 0)).get(0).value(), PriceEvent.class);
        assertEventData(priceEventData);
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
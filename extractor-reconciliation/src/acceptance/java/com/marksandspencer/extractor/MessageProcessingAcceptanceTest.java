package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.factory.PriceReconciliationDataFactory;
import com.marksandspencer.extractor.handler.PriceMessageHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceDataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;

import io.restassured.http.ContentType;
import org.json.simple.parser.ParseException;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {"security.basic.enabled = false"})
@DirtiesContext
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRICE = "sample-I0020.xml";

    private static final String FILE_NAME_STORE = "sample-I0165.xml";

    private static final String FILE_NAME_WHOLESALE = "sample-I0036.xml";

    private static final String IDOC_NUM = "0000002360601635";

    private static final String MSG_ID = "807877a855cd11e9a8ea00001a7619ba";

    private PriceReconciliationData priceReconciliationData = new PriceReconciliationData();

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @LocalServerPort
    private int port;

    @Value("${kafka.topic.i0020}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @MockBean(name = "priceMessageHandler")
    private PriceMessageHandler mockPriceMessageHandler;


    @Autowired
    private PriceDataIntegrityRepository priceDataIntegrityRepository;

    @Autowired
    private Listener listener;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<String, String> template;


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);

    }

    @After
    public void tearDown() {
        priceDataIntegrityRepository.deleteById(IDOC_NUM);
    }


    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    @Test
    public void shouldCreateReconDataFromInputForI200() throws InterruptedException, ParseException {
        createTestPriceReconciliationData();
        addMessageFromFile(FILE_NAME_PRICE);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }

    @Test
    public void shouldCreateReconDataFromInputForI165() throws InterruptedException, ParseException {
        createTestPriceReconciliationData();
        addMessageFromFile(FILE_NAME_STORE);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }


    @Test
    public void shouldCreateReconDataFromInputForI036() throws InterruptedException, ParseException {
        createTestPriceReconciliationData();
        addMessageFromFile(FILE_NAME_WHOLESALE);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }

    @Test
    public void shouldStopStartKafkaListener()  throws InterruptedException, ParseException  {
        addMessageFromFile(FILE_NAME_STORE);
        verify(mockPriceMessageHandler, times(1)).handleMessage(any());
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get("http://localhost:" + port + "/api/recon/v1/stop");
        addMessageFromFile(FILE_NAME_STORE);
        verifyZeroInteractions(mockPriceMessageHandler);
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get("http://localhost:" + port + "/api/recon/v1/start");
        verify(mockPriceMessageHandler, times(1)).handleMessage(any());
    }



    private  void createTestPriceReconciliationData() {
        PriceReconciliationData testPrice = PriceReconciliationDataFactory.createReconciliationData(IDOC_NUM);
        priceDataIntegrityRepository.save(testPrice);

    }


    private void getUpdateEventResultSet() {
        priceReconciliationData  = priceDataIntegrityRepository.findByIdocNumber(IDOC_NUM);
    }

    private void assertPriceUpdateData() throws InterruptedException {
        assertEquals(priceReconciliationData.getMessageId(), MSG_ID);
    }



}

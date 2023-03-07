package com.marksandspencer.extractor;


import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.factory.PriceReconciliationDataFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceDataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;

import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.TimeUnit;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
@ActiveProfiles("acceptanceTest")
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRICE = "sample-I0020.xml";

    private static final String FILE_NAME_STORE = "sample-I0165.xml";

    private static final String FILE_NAME_WHOLESALE = "sample-I0036.xml";

    private static final String IDOC_NUM = "0000002360601635";

    private static final String MSG_ID = "807877a855cd11e9a8ea00001a7619ba";

    private PriceReconciliationData priceReconciliationData = new PriceReconciliationData();

    @Value("${kafka.topic.i0020}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    @Autowired
    private PriceDataIntegrityRepository priceDataIntegrityRepository;

    @Autowired
    private Listener listener;

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();


    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());

    }

    @AfterEach
    public void tearDown() {
        priceDataIntegrityRepository.deleteById(IDOC_NUM);
    }


    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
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
    public void testPriceReconciliationScheduler() {
        createTestPriceReconciliationSchedulerData();
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);

        List<PriceReconciliationData> priceReconciliationData = priceDataIntegrityRepository.findByCreatedTimeStampLessThan(purgeLimit);
        assertEquals(1, priceReconciliationData.size());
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

    private void createTestPriceReconciliationSchedulerData() {
        Instant date = LocalDateTime.of(2018, 10, 12, 8, 36, 3).toInstant(ZoneOffset.UTC);
        PriceReconciliationData priceReconciliationData = new PriceReconciliationData();
        priceReconciliationData.setIdocNumber(IDOC_NUM);
        priceReconciliationData.setMessageId("807877a855cd11e9a8ea00001a7619ba");
        priceReconciliationData.setCreatedTimeStamp(date);

        priceDataIntegrityRepository.save(priceReconciliationData);
    }

}

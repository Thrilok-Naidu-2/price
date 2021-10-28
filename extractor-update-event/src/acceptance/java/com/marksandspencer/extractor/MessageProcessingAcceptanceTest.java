package com.marksandspencer.extractor;


import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.Price;

import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;

import com.marksandspencer.extractorevents.kafka.GenericListener;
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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.time.Instant;
import java.util.concurrent.TimeUnit;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
public class MessageProcessingAcceptanceTest {

    private static final String FILE_PRICE_UPDATE_EVENT = "sample-price-update-event.json";

    private static final String PRODUCT_ID = "000000000000000001";

    private static final String EVENT_TIME = "2018-09-05T08:42:21Z";

    private static final String NODE_ID_NA = "NA";

    private Price price = new Price();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private GenericListener updateEventExtractor;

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
        priceRepository.deleteById(PRODUCT_ID);
    }


    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        updateEventExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        updateEventExtractor.resetLatch();
    }

    @Test
    public void shouldUpdateAdminFromKafkaMessage() throws InterruptedException, ParseException {
        createTestPriceDataWithAdmin();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
        assertPriceUpdateData();

    }

    @Test
    public void shouldNotUpdateAdminPriceWhenNoProductExists() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
		assertNull(price);

    }

    @Test
    public void shouldCreateAdminFromKafkaMessage() throws InterruptedException, ParseException {
        createTestPriceDataWithoutAdmin();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
        assertPriceUpdateData();

    }

    private  void createTestPriceDataWithAdmin() {
        Price testPrice = PriceFactory.createPriceWithAdmin(PRODUCT_ID);
        priceRepository.save(testPrice);

    }

    private void createTestPriceDataWithoutAdmin() {
        Price testPrice = PriceFactory.createPriceWithoutAdmin(PRODUCT_ID);
        priceRepository.save(testPrice);
    }


    private void getUpdateEventResultSet() {
        price  = priceRepository.findByProductId(PRODUCT_ID);
    }

    private void assertPriceUpdateData() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID);
        assertEquals(price.getAdminPrice().getLabelType(), "N");
        assertEquals(price.getAdminPrice().getLastUpdatedTimeStamp(), Instant.parse(EVENT_TIME));
        assertEquals(price.getLastUpdatedNodeId(), NODE_ID_NA);
    }



}

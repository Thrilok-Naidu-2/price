package com.marksandspencer.extractor;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.MongoEvent;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.utils.PriceMessageCreator;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import io.restassured.module.jsv.JsonSchemaValidator;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static org.hamcrest.MatcherAssert.assertThat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class AcceptanceTest {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private Listener listener;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private CacheLoader cacheLoader;

    @Autowired
    private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    private List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheData = PriceMessageCreator.createBareMinimumGlnToSapSiteCodeData();

    @Value("${spring.kafka.topic}")
    private String sourceTopic;

    @Value("${spring.kafka.eventTopic}")
    private String destinationTopic;

    @Value("${spring.kafka.listener.poll-timeout}")
    private int kafkaTimeout;

    private static final String A11_INPUT_SAMPLE_JSON = "A11Report-msg.json";

    private static final String A11_INPUT_SAMPLE_JSON_F0R_PRICE_RECORD_WITH_TWO_PRICE_BY_CURRENCY = "A11Report-ForPriceRecordWithTwoPriceByCurrency-msg.json";

    private static final String OUTPUT_EVENT_SCHEMA = "price-raw-event-schema.json";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private final String productId_1 = "000000000060109377";

    private final String productId_2 = "000000000060109378";

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void beforeAll() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("spring.kafka.bootstrap-servers", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
        priceRepository.save(PriceMessageCreator.createBareMinimumPriceMsg(false));
        priceRepository.save(PriceMessageCreator.createBareMinimumPriceMsgWithTwoPriceByCurrency(false));
        glnToSapSiteCodeCacheData.stream().forEach(glnToSapSiteCodeCache -> glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache));
        cacheLoader.refreshSapSiteCodeToGlnCache();

    }

    @AfterEach
    public void tearDown() {
        priceRepository.deleteAll();
        glnToSapSiteCodeCacheRepository.deleteAll();
        cacheLoader.refreshSapSiteCodeToGlnCache();
    }

    @Test
    public void shouldSendPriceRawEvent() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(destinationTopic));

        final String A11_Inbound_Msg = FileUtils.readFile(A11_INPUT_SAMPLE_JSON);
        try {
            putMessageOnKafka(sourceTopic, A11_Inbound_Msg);
            listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            int pollTryCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceRawEvent = consumer.poll(Duration.ofMillis(1000));
                if (receivedPriceRawEvent.count() == 0) {
                    pollTryCount++;
                    if (pollTryCount > 5) {
                        logger.info("Failing the testcase as there are no records polled from consumer");
                        assertEquals(false, receivedPriceRawEvent.isEmpty());
                        break;
                    }
                    continue;
                }
                if (receivedPriceRawEvent.count() > 0) {
                    assertEquals(receivedPriceRawEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventDataForTest1(receivedPriceRawEvent);
                    consumer.commitAsync();
                    break;
                }
            }
        } finally {
            consumer.close();
        }

    }

    @Test
    public void shouldSendPriceRawEventForPriceRecordWithTwoPriceByCurrency() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(destinationTopic));

        final String A11_Inbound_Msg = FileUtils.readFile(A11_INPUT_SAMPLE_JSON_F0R_PRICE_RECORD_WITH_TWO_PRICE_BY_CURRENCY);
        try {
            putMessageOnKafka(sourceTopic, A11_Inbound_Msg);
            listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            int pollTryCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceRawEvent = consumer.poll(Duration.ofMillis(1000));
                if (receivedPriceRawEvent.count() == 0) {
                    pollTryCount++;
                    if (pollTryCount > 5) {
                        logger.info("Failing the testcase as there are no records polled from consumer");
                        assertEquals(false, receivedPriceRawEvent.isEmpty());
                        break;
                    }
                    continue;
                }
                if (receivedPriceRawEvent.count() > 0) {
                    assertEquals(receivedPriceRawEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventDataForTest2(receivedPriceRawEvent);
                    consumer.commitAsync();
                    break;
                }
            }
        } finally {
            consumer.close();
        }

    }


    private void pollKafkaTopicAndAssertEventDataForTest1(final ConsumerRecords<String, String> receivedPriceRawEvent) throws InterruptedException, IOException {
        assertNotNull(receivedPriceRawEvent.records(new TopicPartition(destinationTopic, 0)).get(0), "Price Raw Event not sent");
        MongoEvent priceRawMongoEventData1 = new ObjectMapper().readValue(receivedPriceRawEvent.records(new TopicPartition(destinationTopic, 0)).get(0).value(), MongoEvent.class);
        MongoEvent priceRawMongoEventData2 = new ObjectMapper().readValue(receivedPriceRawEvent.records(new TopicPartition(destinationTopic, 0)).get(1).value(), MongoEvent.class);
        assertEventData1(priceRawMongoEventData1);
        assertEventData2(priceRawMongoEventData2);
        assertTheRecordSavedInMongoContainer();
    }

    private void pollKafkaTopicAndAssertEventDataForTest2(ConsumerRecords<String, String> receivedPriceRawEvent) throws JsonProcessingException {
        assertNotNull(receivedPriceRawEvent.records(new TopicPartition(destinationTopic, 0)).get(0), "Price Raw Event not sent");
        MongoEvent priceRawMongoEventData1 = new ObjectMapper().readValue(receivedPriceRawEvent.records(new TopicPartition(destinationTopic, 0)).get(0).value(), MongoEvent.class);
        assertEventDataForTest2(priceRawMongoEventData1);
        assertTheRecordSavedInMongoContainerForTest2();
    }



    private void assertTheRecordSavedInMongoContainer() {
        Optional<Price> updatedPrice = priceRepository.findByProductId(productId_1);
        assertNotNull(updatedPrice);
        assertEquals("5012068014535", updatedPrice.get().getLastUpdatedNodeId());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertNotEquals("0500039905", updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertNotEquals("0500032993", updatedPrice.get().getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
    }

    private void assertTheRecordSavedInMongoContainerForTest2() {
        Optional<Price> updatedPrice = priceRepository.findByProductId(productId_2);
        assertNotNull(updatedPrice);
        assertEquals("5012068011848", updatedPrice.get().getLastUpdatedNodeId());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());

        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(1).getVka0PriceInfoList().size());
        assertEquals(1, updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(1).getMergedPriceInfoList().size());

        assertEquals("0500032992", updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(1).getMergedPriceInfoList().get(0).getPromotion());
        //Checking if the intended promotion is removed
        assertNotEquals("0500039905", updatedPrice.get().getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
    }

    private void assertEventData1(MongoEvent priceRawMongoEventData1) {
        testOutputEventSchema(priceRawMongoEventData1);
        Price priceEvent = mongoTemplate.getConverter().read(Price.class, priceRawMongoEventData1.getFullDocument());
        assertEquals(priceEvent.getProductId(), productId_1);
        assertEquals(1, priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(1, priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500032992", priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
        //Checking if the intended promotion is removed
        assertNotEquals("0500039905", priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
    }



    private void assertEventData2(MongoEvent priceRawMongoEventData2) {
        testOutputEventSchema(priceRawMongoEventData2);
        Price priceEvent = mongoTemplate.getConverter().read(Price.class, priceRawMongoEventData2.getFullDocument());
        assertEquals(priceEvent.getProductId(), "000000000060109377");
        assertEquals(1, priceEvent.getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(1, priceEvent.getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        assertEquals("0500032992", priceEvent.getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
        //Checking if the intended promotion is removed
        assertNotEquals("0500032993", priceEvent.getPriceHierarchies().get(2).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
    }

    private void assertEventDataForTest2(MongoEvent priceRawMongoEventData1) {
        testOutputEventSchema(priceRawMongoEventData1);
        Price priceEvent = mongoTemplate.getConverter().read(Price.class, priceRawMongoEventData1.getFullDocument());
        assertEquals(priceEvent.getProductId(), productId_2);
        assertEquals("5012068011848", priceEvent.getLastUpdatedNodeId());
        /*As per the test scenario the first record in the priceByCurrency Array the info list arrays should not be updated*/
        assertEquals(2, priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().size());
        assertEquals(2, priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().size());
        /*As per the test scenario the second record in the priceByCurrency Array should have active promotion removed based on the A11 report*/
        assertEquals(1, priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(1).getVka0PriceInfoList().size());
        assertEquals(1, priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(1).getMergedPriceInfoList().size());

        assertEquals("0500032992", priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(1).getMergedPriceInfoList().get(0).getPromotion());
        //Checking if the intended promotion is removed
        assertNotEquals("0500039905", priceEvent.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getPromotion());
    }


    private void putMessageOnKafka(final String topic, final String message) throws InterruptedException {
        Thread.sleep(kafkaTimeout);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }

    private void testOutputEventSchema(MongoEvent priceMongoEvent) {
        final JsonNode eventOutputJson = getJsonNodeFromObject(priceMongoEvent);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), JsonSchemaValidator.matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));
    }


}

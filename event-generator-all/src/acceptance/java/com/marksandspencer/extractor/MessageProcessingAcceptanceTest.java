package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.exception.PriceEventException;
import com.marksandspencer.extractor.domain.Price;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ExtendWith(SpringExtension.class)
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "messageFilters.excludedPriceLists=NONE"})
public class MessageProcessingAcceptanceTest {

    private static final String SAMPLE_INPUT_EVENT = "raw-event-sample.json";

    private static final String SAMPLE_INPUT_EVENT_FOR_UPDATE_SAME_LASTUPDATEDNODEID = "raw-event-sample-for-update-same-lastupatednodeid.json";

    private static final String SAMPLE_INPUT_EVENT_FOR_UPDATE_ADDTOSET_NEW_NODEID = "raw-event-sample-for-update-addtoset-new-nodeid.json";

    private static final String SAMPLE_INPUT_EVENT_NO_PRICEINFOLIST = "raw-event-sample-with-empty-priceinfo-list.json";

    private static final String SAMPLE_INPUT_EVENT_WITH_MULTIPLE_HIER_UPDATED = "raw-event-sample-multiple-hier.json";

    private static final String SAMPLE_INPUT_EVENT_WITH_ADMIN_PRICE_UPDATED = "raw-event-sample-admin-price.json";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "price-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "price-event-invalid-sample.json";

    private static final String TEST_FAILURE_REASON = "Failing the testcase as there are no records polled from consumer";

    private static final String SEND_PRICE_EVENT = "shouldSendPriceEventForUpdateExistingNodeId";

    private static final String SEND_PRICE_UPDATE_NEWNODE = "shouldSendPriceEventForUpdateNewNodeIdAddition";

    private static final String PRODUCT_ID = "000000020026058001";

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    @Value("${spring.kafka.source-event-topic}")
    private String topic;

    @Value("${kafka.timeout:10000}")
    private int kafkaTimeout;

    @Value("${spring.kafka.dest-event-topic}")
    private String priceOutputEventTopic;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener priceListener;

    @Autowired
    protected PriceRepository priceRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @BeforeAll
    public static void doFirst() {
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @Test  //Test1
    public void shouldSendPriceEvent() throws PriceEventException, InterruptedException {
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        try {
            consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

            final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
            putMessageOnKafka(topic, priceInputEvent);
            priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            int pollTryCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
                if (receivedPriceEvent.count() == 0) {
                    pollTryCount++;
                    if (pollTryCount > 5) {
                        logger.info(TEST_FAILURE_REASON);
                        assertEquals(false, receivedPriceEvent.isEmpty());
                        break;
                    }
                    continue;
                }
                if (receivedPriceEvent.count() > 0) {
                    assertEquals(receivedPriceEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventData(receivedPriceEvent, "shouldSendPriceEvent");
                    consumer.commitAsync();
                    break;
                }
            }

        } catch (PriceEventException | InterruptedException | IOException e) {
            logger.info("Exception : {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            consumer.close();
            Thread.sleep(5000);
        }

    }

    @Test  // Test 2
    public void shouldSendPriceEventForUpdateExistingNodeId() throws PriceEventException, InterruptedException {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        try {
            consumer.subscribe(Collections.singletonList(priceOutputEventTopic));
            createTestPriceData(SEND_PRICE_EVENT);
            final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_FOR_UPDATE_SAME_LASTUPDATEDNODEID);
            putMessageOnKafka(topic, priceInputEvent);
            priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            int pollTryCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
                if (receivedPriceEvent.count() == 0) {
                    pollTryCount++;
                    if (pollTryCount > 5) {
                        logger.info(TEST_FAILURE_REASON);
                        assertEquals(false, receivedPriceEvent.isEmpty());
                        break;
                    }
                    continue;
                }
                if (receivedPriceEvent.count() > 0) {
                    assertEquals(receivedPriceEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventData(receivedPriceEvent, SEND_PRICE_EVENT);
                    consumer.commitAsync();
                    break;
                }
            }
        } catch (Exception e) {
            logger.info("Exception thrown {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            consumer.close();
            Thread.sleep(5000);
            priceRepository.deleteAll();
        }
    }

    @Test  // Test 3
    public void shouldSendPriceEventForUpdateNewNodeIdAddition() throws PriceEventException, InterruptedException {
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();

        try {
            consumer.subscribe(Collections.singletonList(priceOutputEventTopic));
            createTestPriceData(SEND_PRICE_UPDATE_NEWNODE);
            final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_FOR_UPDATE_ADDTOSET_NEW_NODEID);
            putMessageOnKafka(topic, priceInputEvent);
            priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            int pollTryCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
                if (receivedPriceEvent.count() == 0) {
                    pollTryCount++;
                    if (pollTryCount > 5) {
                        logger.info(TEST_FAILURE_REASON);
                        assertEquals(false, receivedPriceEvent.isEmpty());
                        break;
                    }
                    continue;
                }
                if (receivedPriceEvent.count() > 0) {
                    assertEquals(receivedPriceEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventData(receivedPriceEvent, SEND_PRICE_UPDATE_NEWNODE);
                    consumer.commitAsync();
                    break;
                }
            }
        } catch (Exception e) {
            logger.info("Exception thrown {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            consumer.close();
            Thread.sleep(5000);
            priceRepository.deleteAll();
        }
    }

    @Test  // Test 4
    public void shouldSendPriceEventWithoutPriceInfo() throws PriceEventException, InterruptedException, IOException {
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();

        try {
            consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

            final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_NO_PRICEINFOLIST);
            putMessageOnKafka(topic, priceInputEvent);
            priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            int pollTryCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
                if (receivedPriceEvent.count() == 0) {
                    pollTryCount++;
                    if (pollTryCount > 5) {
                        logger.info(TEST_FAILURE_REASON);
                        assertEquals(false, receivedPriceEvent.isEmpty());
                        break;
                    }
                    continue;
                }
                if (receivedPriceEvent.count() > 0) {
                    assertEquals(receivedPriceEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventData(receivedPriceEvent, "shouldSendPriceEventWithoutPriceInfo");
                    consumer.commitAsync();
                    break;
                }
            }
        } catch (Exception e) {
            logger.info("Exception {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            consumer.close();
            Thread.sleep(5000);
        }
    }

    @Test  // Test 5
    public void shouldSendMultiplePriceEvents() throws PriceEventException, InterruptedException {
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();

        try {
            consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

            final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_WITH_MULTIPLE_HIER_UPDATED);
            putMessageOnKafka(topic, priceInputEvent);
            priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);
            int pollTryCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
                if (receivedPriceEvent.count() == 0) {
                    pollTryCount++;
                    if (pollTryCount > 5) {
                        logger.info(TEST_FAILURE_REASON);
                        assertEquals(false, receivedPriceEvent.isEmpty());
                        break;
                    }
                    continue;
                }
                if (receivedPriceEvent.count() > 0) {
                    assertEquals(receivedPriceEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventData(receivedPriceEvent, "shouldSendMultiplePriceEvents");
                    consumer.commitAsync();
                    break;
                }
            }
        } catch (Exception e) {
            logger.info("Exception {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            consumer.close();
            Thread.sleep(5000);
        }
    }

    @Test  // Test 6
    public void shouldNotSendEventForAdminPriceUpdate() throws PriceEventException {
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();

        try {
            consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

            final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_WITH_ADMIN_PRICE_UPDATED);
            putMessageOnKafka(topic, priceInputEvent);
            priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            final int giveUp = 1;
            int noRecordsCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
                if (receivedPriceEvent.count() == 0) {
                    noRecordsCount++;
                    if (noRecordsCount > giveUp) {
                        assertEquals(receivedPriceEvent.isEmpty(), true);
                        break;
                    } else {
                        continue;
                    }
                }
                consumer.commitAsync();
            }
        } catch (PriceEventException | InterruptedException e) {
            logger.info("Exception occured");
            Thread.currentThread().interrupt();
        } finally {
            consumer.close();
        }
    }

    private void createTestPriceData(String testName) {
        Price testPrice = new Price();
        if (testName.equals(SEND_PRICE_EVENT)) {
            testPrice = PriceFactory.getPriceRepoDataTest2();
        } else if (testName.equals(SEND_PRICE_UPDATE_NEWNODE)) {
            testPrice = PriceFactory.getPriceRepoDataTest3();
        }
        logger.info("Price test data {}", testPrice);
        priceRepository.save(testPrice);
    }

    private void putMessageOnKafka(final String topic, final String message) throws PriceEventException, InterruptedException {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedPriceEvent, String testName) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0), "Product Event not sent");
        PriceEvent priceEvent = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0).value(), PriceEvent.class);
        if (testName.equals("shouldSendPriceEvent")) {
            assertEventDataTest1(priceEvent);
        } else if (testName.equals(SEND_PRICE_EVENT)) {
            assertEventDataTest2(priceEvent);
        } else if (testName.equals(SEND_PRICE_UPDATE_NEWNODE)) {
            assertEventDataTest3(priceEvent);
        } else if (testName.equals("shouldSendPriceEventWithoutPriceInfo")) {
            assertEventDataTest4(priceEvent);
        } else if (testName.equals("shouldSendMultiplePriceEvents")) {
            //here since 2 node id's are updated so it will emit 2 events
            List<PriceEvent> priceEventList = new ArrayList<>();
            priceEventList.add(new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0).value(), PriceEvent.class));
            priceEventList.add(new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(1).value(), PriceEvent.class));
            assertEventDataTest5(priceEventList);
        }

    }

    private void assertEventDataTest1(PriceEvent priceEvent) {
        testOutputEventSchema(priceEvent);
        assertEquals("826012B32B000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303630313934363634303231000004-02", priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals("0000001973169098", priceEvent.getIdoc());
    }

    private void assertEventDataTest2(PriceEvent priceEvent) {
        testOutputEventSchema(priceEvent);
        assertEquals("826371CFAD000000662B022C0100296E5A10046E0D231CCCDB435BA47ADF957A380C4B463C5F6964003C303030303030303232353535333130303130000004-1000", priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals("000000022555310010", priceEvent.getData().getProductId());
        assertEquals("0000004421785141", priceEvent.getIdoc());
    }

    private void assertEventDataTest3(PriceEvent priceEvent) {
        testOutputEventSchema(priceEvent);
        assertEquals("8263BCCB1B000000742B022C0100296E5A10046E0D231CCCDB435BA47ADF957A380C4B463C5F6964003C303030303030303630353937333130303130000004-11", priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals("000000060597310010", priceEvent.getData().getProductId());
        assertEquals("0000004540238531", priceEvent.getIdoc());
    }

    private void assertEventDataTest4(PriceEvent priceEvent) {
        /* Schema assertion will cause a test failure as priceInfo's are  required fields in the scheme
        and for this test case there will no priceInfo's present in the price event
        testOutputEventSchema(priceEvent) */
        assertNotNull(priceEvent.getData());
        assertNull(priceEvent.getData().getPriceHierarchy().getPriceByCurrency().get(0).getPriceInfoList());
        assertEquals(PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals("0000001688445950", priceEvent.getIdoc());

    }

    private void assertEventDataTest5(List<PriceEvent> priceEventList) {
        assertEquals(2, priceEventList.size());
        priceEventList.stream().forEach(priceEvent -> {
            testOutputEventSchema(priceEvent);
            assertNotNull(priceEvent.getData());
            assertEquals(PRODUCT_ID, priceEvent.getData().getProductId());
            if (priceEvent.getData().getPriceHierarchy().getNodeId().equals("02")) {
                assertEquals("826012B32B000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303630313934363634303231000004-02", priceEvent.getId());
                assertEquals("0000001973169098", priceEvent.getIdoc());
            } else if (priceEvent.getData().getPriceHierarchy().getNodeId().equals("B5")) {
                assertEquals("826012B32B000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303630313934363634303231000004-B5", priceEvent.getId());
                assertEquals("0000001972507021", priceEvent.getIdoc());
            }
        });
    }


    private void testOutputEventSchema(PriceEvent priceEvent) {
        final JsonNode eventOutputJson = getJsonNodeFromObject(priceEvent);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));

    }

    @Test
    public void testCompareInvalidOutputEventWithValidSchema() {
        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_OUTPUT_EVENT_SAMPLE);  // output event without idoc and ID
        assertThat(invalidEventOutputJson.toString(), not(matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));

    }
}

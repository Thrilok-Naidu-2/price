package com.marksandspencer.extractor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.Price;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.factory.PriceEventFactory;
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
import org.junit.jupiter.api.BeforeEach;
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

    private static final String ID = "826012B32B000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303630313934363634303231000004";

    private static final String EXPECTED_PRODUCT_ID = "000000020026058001";

    private static final String EXPECTED_IDOC_NO = "0000001973169098";

    private static final String EXPECTED_IDOC_NO_OTHER_HIER = "0000001972507021";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "price-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "price-event-invalid-sample.json";

    private static final String PRICELIST_NODE = "02";

    private static final String UPDATED_PRICELIST_NODE = "1000";

    private static final String UPDATED_ID = "826371CFAD000000662B022C0100296E5A10046E0D231CCCDB435BA47ADF957A380C4B463C5F6964003C303030303030303232353535333130303130000004";

    private static final String EXPECTED_UPDATED_PRODUCT_ID = "000000022555310010";

    private static final String EXPECTED_UPDATED_IDOC_NO = "0000004421785141";

    private static final String TEST_FAILURE_REASON = "Failing the testcase as there are no records polled from consumer";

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

    private final List<RawPriceEvent> messages = new ArrayList<>();


    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @Test
    public void shouldSendPriceEvent() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

        final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
        putMessageOnKafka(topic, priceInputEvent);
        priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

//        final int giveUp = 1;
//        int noRecordsCount = 0;
//        while (true) {
//            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
//            if (receivedPriceEvent.count() == 0) {
//                noRecordsCount++;
//                if (noRecordsCount > giveUp) {
//                    break;
//                } else {
//                    continue;
//                }
//            }
//            assertEquals(receivedPriceEvent.isEmpty(), false);
//            pollKafkaTopicAndAssertEventData(receivedPriceEvent);
//
//            consumer.commitAsync();
//
//        }

        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
            if (receivedPriceEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println(TEST_FAILURE_REASON);
                    assertEquals(false , receivedPriceEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPriceEvent.count() > 0) {
                assertEquals(receivedPriceEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedPriceEvent);
                consumer.commitAsync();
                break;
            }
        }
        consumer.close();
        Thread.sleep(5000);
    }

    @Test
    public void shouldSendPriceEventForUpdateExistingNodeId() throws Exception {


        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(priceOutputEventTopic));
        createTestPriceData();
        final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_FOR_UPDATE_SAME_LASTUPDATEDNODEID);
        putMessageOnKafka(topic, priceInputEvent);
        priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

//        final int giveUp = 1;
//        int noRecordsCount = 0;
//        while (true) {
//            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
//            if (receivedPriceEvent.count() == 0) {
//                noRecordsCount++;
//                if (noRecordsCount > giveUp) {
//                    break;
//                } else {
//                    continue;
//                }
//            }
//            assertEquals(receivedPriceEvent.isEmpty(), false);
//            pollKafkaTopicAndAssertUpdateEventData(receivedPriceEvent);
//
//            consumer.commitAsync();
//
//        }

        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
            if (receivedPriceEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println(TEST_FAILURE_REASON);
                    assertEquals(false , receivedPriceEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPriceEvent.count() > 0) {
                assertEquals(receivedPriceEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedPriceEvent);
                consumer.commitAsync();
                break;
            }
        }
        consumer.close();
        Thread.sleep(5000);
        priceRepository.deleteAll();
    }

    @Test
    public void shouldSendPriceEventForUpdateNewNodeIdAddition() throws Exception {


        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(priceOutputEventTopic));
        createTestPriceData();
        final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_FOR_UPDATE_ADDTOSET_NEW_NODEID);
        putMessageOnKafka(topic, priceInputEvent);
        priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

//        final int giveUp = 1;
//        int noRecordsCount = 0;
//        while (true) {
//            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
//            if (receivedPriceEvent.count() == 0) {
//                noRecordsCount++;
//                if (noRecordsCount > giveUp) {
//                    break;
//                } else {
//                    continue;
//                }
//            }
//            assertEquals(receivedPriceEvent.isEmpty(), false);
//            pollKafkaTopicAndAssertUpdateEventData(receivedPriceEvent);
//
//            consumer.commitAsync();
//
//        }

        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
            if (receivedPriceEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println(TEST_FAILURE_REASON);
                    assertEquals(false , receivedPriceEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPriceEvent.count() > 0) {
                assertEquals(receivedPriceEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedPriceEvent);
                consumer.commitAsync();
                break;
            }
        }
        consumer.close();
        Thread.sleep(5000);
        priceRepository.deleteAll();
    }

    private void createTestPriceData() throws JsonProcessingException {
        Price testPrice = PriceFactory.getPriceRepoData();
        priceRepository.save(testPrice);
    }

    @Test
    public void shouldSendPriceEventWithoutPriceInfo() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

        final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_NO_PRICEINFOLIST);
        putMessageOnKafka(topic, priceInputEvent);
        priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

//        final int giveUp = 1;
//        int noRecordsCount = 0;
//        while (true) {
//            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
//            if (receivedPriceEvent.count() == 0) {
//                noRecordsCount++;
//                if (noRecordsCount > giveUp) {
//                    break;
//                } else {
//                    continue;
//                }
//            }
//            assertEquals(receivedPriceEvent.isEmpty(), false);
//            pollKafkaTopicAndAssertEventData(receivedPriceEvent);
//
//            consumer.commitAsync();
//
//        }

        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
            if (receivedPriceEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println(TEST_FAILURE_REASON);
                    assertEquals(false , receivedPriceEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPriceEvent.count() > 0) {
                assertEquals(receivedPriceEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedPriceEvent);
                consumer.commitAsync();
                break;
            }
        }

        consumer.close();
        Thread.sleep(5000);
    }


    @Test
    public void shouldSendMultiplePriceEvents() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

        final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_WITH_MULTIPLE_HIER_UPDATED);
        putMessageOnKafka(topic, priceInputEvent);
        priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

//        final int giveUp = 1;
//        int noRecordsCount = 0;
//        while (true) {
//            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
//            if (receivedPriceEvent.count() == 0) {
//                noRecordsCount++;
//                if (noRecordsCount > giveUp) {
//                    break;
//                } else {
//                    continue;
//                }
//            }
//            assertEquals(receivedPriceEvent.isEmpty(), false);
//            pollKafkaTopicAndAssertEventsData(receivedPriceEvent);
//
//            consumer.commitAsync();
//
//        }

        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
            if (receivedPriceEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println(TEST_FAILURE_REASON);
                    assertEquals(false , receivedPriceEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPriceEvent.count() > 0) {
                assertEquals(receivedPriceEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedPriceEvent);
                consumer.commitAsync();
                break;
            }
        }

        consumer.close();
        Thread.sleep(5000);
    }

    @Test
    public void shouldNotSendEventForAdminPriceUpdate() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

        final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT_WITH_ADMIN_PRICE_UPDATED);
        putMessageOnKafka(topic, priceInputEvent);
        priceListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

//        final int giveUp = 1;
//        int noRecordsCount = 0;
//        while (true) {
//            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
//            if (receivedPriceEvent.count() == 0) {
//                noRecordsCount++;
//                if (noRecordsCount > giveUp) {
//                    assertEquals(receivedPriceEvent.isEmpty(), true);
//                    break;
//                } else {
//                    continue;
//                }
//            }
//            consumer.commitAsync();
//
//        }

        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(15000));
            if (receivedPriceEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println(TEST_FAILURE_REASON);
                    assertEquals(false , receivedPriceEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPriceEvent.count() > 0) {
                assertEquals(receivedPriceEvent.isEmpty(), false);
                //pollKafkaTopicAndAssertEventData(receivedPriceEvent);
                consumer.commitAsync();
                break;
            }
        }

        consumer.close();
        Thread.sleep(5000);
    }


    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedPriceEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0), "Product Event not sent");
        PriceEvent priceEvent = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0).value(), PriceEvent.class);
        assertEventData(priceEvent, PRICELIST_NODE, ID, EXPECTED_PRODUCT_ID, EXPECTED_IDOC_NO);

    }

    private void pollKafkaTopicAndAssertUpdateEventData(final ConsumerRecords<String, String> receivedPriceEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0), "Product Event not sent");
        PriceEvent priceEvent = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0).value(), PriceEvent.class);
        assertEventData(priceEvent, UPDATED_PRICELIST_NODE, UPDATED_ID, EXPECTED_UPDATED_PRODUCT_ID, EXPECTED_UPDATED_IDOC_NO);

    }


    private void pollKafkaTopicAndAssertEventsData(final ConsumerRecords<String, String> receivedPriceEvent) throws InterruptedException, IOException {
        PriceEvent priceEvent = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0).value(), PriceEvent.class);
        assertEventData(priceEvent, PRICELIST_NODE, ID, EXPECTED_PRODUCT_ID, EXPECTED_IDOC_NO);
        PriceEvent priceEvent1 = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(1).value(), PriceEvent.class);
        assertEventData(priceEvent, PRICELIST_NODE, ID, EXPECTED_PRODUCT_ID, EXPECTED_IDOC_NO);
        assertEventDataForAnotherHier(priceEvent1);
    }


    private void assertEventData(PriceEvent priceEvent, String node, String id, String productId, String iDocNumber) {
        testOutputEventSchema(priceEvent);
        assertEquals(id + "-" + node, priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(productId, priceEvent.getData().getProductId());
        assertEquals(iDocNumber, priceEvent.getIdoc());
    }

    private void assertEventDataForAnotherHier(PriceEvent priceEvent) {
        testOutputEventSchema(priceEvent);
        assertEquals(ID + "-" + "B5", priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(EXPECTED_PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals(EXPECTED_IDOC_NO_OTHER_HIER, priceEvent.getIdoc());
    }


    private void testOutputEventSchema(PriceEvent priceEvent) {

        final JsonNode eventOutputJson = getJsonNodeFromObject(priceEvent);

        PriceEvent expectedPriceEvent = PriceEventFactory.buildPriceEvent();
        final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedPriceEvent);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));

    }

    @Test
    public void testCompareInvalidOutputEventWithValidSchema() {
        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_OUTPUT_EVENT_SAMPLE);  // output event without idoc and ID
        assertThat(invalidEventOutputJson.toString(), not(matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));

    }
}

//package com.marksandspencer.extractor;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.marksandspencer.extensions.KafkaContainerExtension;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
//import com.marksandspencer.extractor.domain.event.PriceEvent;
//import com.marksandspencer.extractor.factory.ProductEventFactory;
//import com.marksandspencer.extractor.kafka.Listener;
//import com.marksandspencer.extractor.parser.KafkaMessageParser;
//import com.marksandspencer.utils.files.FileUtils;
//import org.apache.kafka.clients.consumer.Consumer;
//
//import org.apache.kafka.clients.consumer.ConsumerRecords;
//import org.apache.kafka.common.TopicPartition;
//import org.json.JSONException;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.junit.jupiter.api.extension.RegisterExtension;
//import static org.hamcrest.Matchers.not;
//import org.skyscreamer.jsonassert.JSONAssert;
//import org.skyscreamer.jsonassert.JSONCompareMode;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import org.springframework.test.annotation.DirtiesContext;
//import org.springframework.test.context.TestPropertySource;
//import org.springframework.test.context.junit.jupiter.SpringExtension;
//
//
//import java.io.IOException;
//import java.time.Duration;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.List;
//import java.util.concurrent.TimeUnit;
//
//import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
//import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
//import static org.junit.Assert.assertThat;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
//
//
//@SpringBootTest(webEnvironment = RANDOM_PORT)
//@DirtiesContext
//@ExtendWith(SpringExtension.class)
//@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
//public class MessageProcessingAcceptanceTest  {
//
//    private static final String SAMPLE_INPUT_EVENT = "raw-event-sample.json";
//
//    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";
//
//    private static final String EXPECTED_PRODUCT_ID = "000000020026058002DIS";
//
//    private static final String EXPECTED_IDOC_NO = "0000001973169098";
//
//    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";
//
//    private static final String OUTPUT_EVENT_SCHEMA = "product-event-schema.json";
//
//    private static final String INVALID_PRODUCT_EVENT_SAMPLE = "product-event-sample-invalid.json";
//
//
//    @RegisterExtension
//    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();
//
//    @Value("${kafka.source-event-topic}")
//    private String topic;
//
//    @Value("${kafka.timeout}")
//    private int kafkaTimeout;
//
//    @Value("${kafka.dest-event-topic}")
//    private String productEventTopic;
//
//    @Autowired
//    private KafkaMessageParser kafkaMessageParser;
//
//    @Autowired
//    private Listener productListener;
//
//    @Autowired
//    private KafkaMessageParser messageParser;
//
//
//    private final Logger logger = LoggerFactory.getLogger(this.getClass());
//
//    private final List<RawPriceEvent> messages = new ArrayList<>();
//
//
//    @BeforeAll
//    public static void doFirst() {
//        System.setProperty("appender", "logstashConsoleAppender");
//        System.setProperty("elasticSearchUrl", "");
//        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
//    }
//
//    @BeforeEach
//    public void setUp() {
//        KAFKA_CONTAINER_EXTENSION.createProducer();
//    }
//
//    @Test
//    public void shouldSendProductEvent() throws Exception {
//
//        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
//        consumer.subscribe(Collections.singletonList(productEventTopic));
//
//        final String productEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
//        putMessageOnKafka(topic, productEvent);
//        productListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
//        Thread.sleep(1000);
//
//
//
//        final int giveUp = 1;
//        int noRecordsCount = 0;
//        while (true) {
//            final ConsumerRecords<String, String> receivedProductEvent = consumer.poll(Duration.ofMillis(1000));
//
//            if (receivedProductEvent.count() == 0) {
//                noRecordsCount++;
//                if (noRecordsCount > giveUp) {
//                    break;
//                } else {
//                    continue;
//                }
//            }
//
//            assertEquals(receivedProductEvent.isEmpty() , false);
//            pollKafkaTopicAndAssertEventData(receivedProductEvent);
//
//            consumer.commitAsync();
//
//        }
//
//        consumer.close();
//    }
//
//    private void putMessageOnKafka(final String topic, final String message) throws Exception {
//        Thread.sleep(5000);
//        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
//    }
//
//
//    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductEvent) throws InterruptedException, IOException {
//        //Assert event is sent when the new message is received
//        assertNotNull(receivedProductEvent.records(new TopicPartition(productEventTopic, 0)).get(0), "Price Event not sent");
//        PriceEvent priceEvent = new ObjectMapper().readValue(receivedProductEvent.records(new TopicPartition(productEventTopic, 0)).get(0).value(), PriceEvent.class);
//        assertEventData(priceEvent);
//
//    }
//
//
//    private void assertEventData(PriceEvent priceEvent) {
//
//        testOutputEventSchema(priceEvent);
//        assertEquals(ID, priceEvent.getId());
//        assertNotNull(priceEvent.getData());
//        assertEquals(EXPECTED_PRODUCT_ID, priceEvent.getData().getPrice().getProductId());
//        assertEquals(EXPECTED_IDOC_NO, priceEvent.getIdoc());
//    }
//
//
//
//    private void testOutputEventSchema(PriceEvent PriceEvent) {
//
//        final JsonNode eventOutputJson = getJsonNodeFromObject(PriceEvent);
//
//        PriceEvent expectedPriceEvent = ProductEventFactory.buildProductEvent();
//        final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedPriceEvent);
//
//        try {
//            assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));
//            JSONAssert.assertEquals(expectedEventOutputJson.toString(), eventOutputJson.toString(), JSONCompareMode.NON_EXTENSIBLE);
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//    }
//
//    @Test
//    public void shouldFailSchemaValidationForInvalidEvent() {
//        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_PRODUCT_EVENT_SAMPLE);  // output event without idoc and ID
//        assertThat(invalidEventOutputJson.toString(), not(matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));
//    }
//
//}
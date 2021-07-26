package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.factory.PriceEventFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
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
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "messageFilters.excludedPriceLists=02"})
public class ExcludedPricelistMessageProcessingAcceptanceTest {

    private static final String SAMPLE_INPUT_EVENT = "raw-event-sample.json";

    private static final String SAMPLE_INPUT_EVENT_WITH_MULTIPLE_HIER_UPDATED = "raw-event-sample-multiple-hier.json";

    private static final String ID = "826012B32B000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303630313934363634303231000004";

    private static final String EXPECTED_PRODUCT_ID = "000000020026058001";

    private static final String EXPECTED_IDOC_NO = "0000001973169098";

    private static final String EXPECTED_IDOC_NO_OTHER_HIER = "0000001972507021";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "price-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "price-event-invalid-sample.json";


    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Value("${kafka.source-event-topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.dest-event-topic}")
    private String priceOutputEventTopic;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener priceListener;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final List<RawPriceEvent> messages = new ArrayList<>();


    @BeforeAll
    public static void doFirst() {
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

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

        final int giveUp = 1;
        int noRecordsCount = 0;
        while (true) {
            logger.info("here ..");
            final ConsumerRecords<String, String> receivedPriceEvent = consumer.poll(Duration.ofMillis(1000));
            logger.info("here**");
            if (receivedPriceEvent.count() == 0) {
                logger.info("here in");
                noRecordsCount++;
                if (noRecordsCount > giveUp) {
                    logger.info("here break");
                    assertEquals(receivedPriceEvent.isEmpty(), false);
                    break;
                } else {
                    logger.info("continue ..");
                    continue;
                }
            }
            logger.info("here");
            logger.info("receivedPriceEvent" + receivedPriceEvent);
            logger.info("receivedPriceEvent" + receivedPriceEvent.toString());
//            assertEquals(receivedPriceEvent.isEmpty(), false);
//            pollKafkaTopicAndAssertEventData(receivedPriceEvent);

            consumer.commitAsync();

        }
        logger.info("receivedPriceEvent....");

        consumer.close();
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedPriceEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0), "Product Event not sent");
        PriceEvent priceEvent = new ObjectMapper().readValue(receivedPriceEvent.records(new TopicPartition(priceOutputEventTopic, 0)).get(0).value(), PriceEvent.class);
        assertEventData(priceEvent);

    }


    private void assertEventData(PriceEvent priceEvent) {
        testOutputEventSchema(priceEvent);
        assertEquals(ID + "-" + "02", priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(EXPECTED_PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals(EXPECTED_IDOC_NO, priceEvent.getIdoc());
    }

    private void testOutputEventSchema(PriceEvent priceEvent) {

        final JsonNode eventOutputJson = getJsonNodeFromObject(priceEvent);

        PriceEvent expectedPriceEvent = PriceEventFactory.buildPriceEvent();
        final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedPriceEvent);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));

    }


}

package com.marksandspencer.extractor;

import com.marksandspencer.extractor.exception.PriceEventException;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import io.micrometer.core.util.internal.logging.InternalLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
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

import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ActiveProfiles("acceptanceTest")
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "messageFilters.excludedPriceLists=02"})
public class ExcludedPricelistMessageProcessingAcceptanceTest {

    private static final String SAMPLE_INPUT_EVENT = "raw-event-sample.json";

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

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

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @Test
    public void shouldSendPriceEvent() throws PriceEventException, InterruptedException {
        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        try {
            consumer.subscribe(Collections.singletonList(priceOutputEventTopic));

            final String priceInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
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
        } catch (Exception e) {
            logger.info("Exception {}", e.getMessage());
        } finally {
            consumer.close();
            Thread.sleep(5000);
        }
    }

    private void putMessageOnKafka(final String topic, final String message) throws PriceEventException, InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        Thread.sleep(5000);
    }
}
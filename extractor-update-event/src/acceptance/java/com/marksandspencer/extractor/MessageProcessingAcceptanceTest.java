package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import com.marksandspencer.utils.files.FileUtils;
import org.json.simple.parser.ParseException;
import org.junit.ClassRule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@DisplayName("Message Processing Acceptance Test")
public class MessageProcessingAcceptanceTest {

    private static final String FILE_PRICE_UPDATE_EVENT = "sample-price-update-event.json";

    private static final String PRODUCT_ID = "000000000000000001";

    private static final String EVENT_TIME = "2018-09-05T08:42:21Z";

    private Price price = new Price();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private GenericListener updateEventExtractor;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<String, String> template;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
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
        template.send(topic, message);
        updateEventExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        updateEventExtractor.resetLatch();
    }

    @Test
    @DisplayName("Should Update Admin From Kafka Message")
    public void shouldUpdateAdminFromKafkaMessage() throws InterruptedException, ParseException {
        createTestPriceDataWithAdmin();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }

    @Test
    @DisplayName("Should Not Update Admin Price When No Product Exists")
    public void shouldNotUpdateAdminPriceWhenNoProductExists() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
        assertNull(price);
    }

    @Test
    @DisplayName("Should Create Admin From Kafka Message")
    public void shouldCreateAdminFromKafkaMessage() throws InterruptedException, ParseException {
        createTestPriceDataWithoutAdmin();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }

    private void createTestPriceDataWithAdmin() {
        Price testPrice = PriceFactory.createPriceWithAdmin(PRODUCT_ID);
        priceRepository.save(testPrice);
    }

    private void createTestPriceDataWithoutAdmin() {
        Price testPrice = PriceFactory.createPriceWithoutAdmin(PRODUCT_ID);
        priceRepository.save(testPrice);
    }

    private void getUpdateEventResultSet() {
        price = priceRepository.findByProductId(PRODUCT_ID);
    }

    private void assertPriceUpdateData() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID);
        assertEquals(price.getAdminPrice().getLabelType(), "N");
        assertEquals(price.getAdminPrice().getLastUpdatedTimeStamp(), Instant.parse(EVENT_TIME));
    }
}

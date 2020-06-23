package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PriceMetadata;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceDataIntegrityRepository;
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

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
@DisplayName("Message Processing Acceptance Test")
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRICE = "sample-I2789.json";

    private static final String FILE_NAME_PRICE_SAME_IDOC = "sample-I2789_same_idoc.json";

    private static final String IDOC_NUM = "0000001688445951";

    private static final String MSG_ID = "bbdf526d558911e7b73900001a7602af";

    private static final String MSG_ID_NEW = "bbdf526d558911e7b73900001a7602df";

    private PriceMetadata priceMetadata = new PriceMetadata();

    @Value("${kafka.topic.i2789}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private PriceDataIntegrityRepository priceDataIntegrityRepository;

    @Autowired
    private Listener listener;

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
    @DisplayName("Should Create Metadata From Input For I 2789")
    public void shouldCreateMetadataFromInputForI2789() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_PRICE);
        getMetadataResultSet();
        assertPriceCreateData();
    }

    @Test
    @DisplayName("Should Update Metadata From Input For I 2789")
    public void shouldUpdateMetadataFromInputForI2789() throws InterruptedException, ParseException {
        addMessageFromFile(FILE_NAME_PRICE);
        addMessageFromFile(FILE_NAME_PRICE_SAME_IDOC);
        getMetadataResultSet();
        assertPriceUpdateData();
    }

    private void getMetadataResultSet() {
        priceMetadata = priceDataIntegrityRepository.findByIdocNumber(IDOC_NUM);
    }

    private void assertPriceCreateData() throws InterruptedException {
        assertEquals(priceMetadata.getAssortmentList().get(0).getMessageId(), MSG_ID);
    }

    private void assertPriceUpdateData() throws InterruptedException {
        assertEquals(priceMetadata.getAssortmentList().get(0).getMessageId(), MSG_ID);
        assertEquals(priceMetadata.getAssortmentList().get(1).getMessageId(), MSG_ID_NEW);
    }
}

package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.factory.PriceReconciliationDataFactory;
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
    @DisplayName("Should Create Recon Data From Input For I 200")
    public void shouldCreateReconDataFromInputForI200() throws InterruptedException, ParseException {
        createTestPriceReconciliationData();
        addMessageFromFile(FILE_NAME_PRICE);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }

    @Test
    @DisplayName("Should Create Recon Data From Input For I 165")
    public void shouldCreateReconDataFromInputForI165() throws InterruptedException, ParseException {
        createTestPriceReconciliationData();
        addMessageFromFile(FILE_NAME_STORE);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }

    @Test
    @DisplayName("Should Create Recon Data From Input For I 036")
    public void shouldCreateReconDataFromInputForI036() throws InterruptedException, ParseException {
        createTestPriceReconciliationData();
        addMessageFromFile(FILE_NAME_WHOLESALE);
        getUpdateEventResultSet();
        assertPriceUpdateData();
    }

    private void createTestPriceReconciliationData() {
        PriceReconciliationData testPrice = PriceReconciliationDataFactory.createReconciliationData(IDOC_NUM);
        priceDataIntegrityRepository.save(testPrice);
    }

    private void getUpdateEventResultSet() {
        priceReconciliationData = priceDataIntegrityRepository.findByIdocNumber(IDOC_NUM);
    }

    private void assertPriceUpdateData() throws InterruptedException {
        assertEquals(priceReconciliationData.getMessageId(), MSG_ID);
    }
}

package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
@DisplayName("Message Processing Acceptance Test")
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRICE = "sample-I0020.xml";

    public static final String FILE_NAME_PRICE_MD_INTERFACE_MISSING = "sample-I0020-mdinterface-missing.xml";

    public static final String FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0020-daterange-exceeds-maximum.xml";

    public static final String FILE_NAME_PRICE_INVALID_FRANCHISE_NAME = "sample-I0020-invalid-franchise.xml";

    private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener priceExtractor;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
        for (String id : ids) {
            dataIntegrityRepository.deleteById(id);
        }
    }

    @Test
    @DisplayName("Should Add One Data Integrity Results For Price From Kafka Message")
    public void shouldAddOneDataIntegrityResultsForPriceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRICE);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(1);
        assertPriceData();
    }

    @Test
    @DisplayName("Should Not Add Data Integrity Results For Location From Kafka Message")
    public void shouldNotAddDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_LOCATION);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(0);
        assertLocationData();
    }

    @Test
    @DisplayName("Should Not Add Data Integrity Results For Message Without Md Interface From Kafka Message")
    public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRICE_MD_INTERFACE_MISSING);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(0);
    }

    @Test
    @DisplayName("Should Not Add Data Integrity Results For Message With Date Range Exceeds Maximum From Kafka Message")
    public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(0);
    }

    @Test
    @DisplayName("Should Not Add Data Integrity Results For Message With Invalid Franchise Name From Kafka Message")
    public void shouldNotAddDataIntegrityResultsForMessageWithInvalidFranchiseNameFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRICE_INVALID_FRANCHISE_NAME);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(0);
    }

    private void getDataIntegrityResultsList() {
        dataIntegrityResults = dataIntegrityRepository.findAll();
    }

    private void assertPriceData() {
        assertEquals(InterfaceType.I0020, dataIntegrityResults.get(0).getInterfaceType());
        assertEquals(dataIntegrityResults.get(0).getSourceTransactionId(), "WBBDLD05_0000001261206889");
        assertEquals(8, dataIntegrityResults.get(0).getMissingMessagesInEs().size());
    }

    private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        priceExtractor.resetLatch();
        template.send(topic, message);
        priceExtractor.getLatch().await();
    }

    private Set<String> getUniqueSourceTransactionIdsFromMessages() {
        final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
        return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
    }

    private void assertLocationData() {
        assertEquals(0, dataIntegrityResults.size());
    }
}

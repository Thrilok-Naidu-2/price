package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.exception.PriceExtractorException;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRICE = "sample-I0020.xml";

    public static final String FILE_NAME_PRICE_MD_INTERFACE_MISSING = "sample-I0020-mdinterface-missing.xml";

    public static final String FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0020-daterange-exceeds-maximum.xml";

    public static final String FILE_NAME_PRICE_INVALID_FRANCHISE_NAME = "sample-I0020-invalid-franchise.xml";

    private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout:600000}")
    private int kafkaTimeout;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener priceExtractor;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;


    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @BeforeAll
    public static void setUpBeforeClass() throws PriceExtractorException {
        System.setProperty("spring.kafka.bootstrap-servers", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
        logger.info("Ids are {}", ids);
        for (String id : ids) {
            dataIntegrityRepository.deleteById(id);
        }
    }

    @Test
    @Disabled
    public void shouldAddOneDataIntegrityResultsForPriceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRICE);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(1);
        assertPriceData();
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_LOCATION);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(0);
        assertLocationData();
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRICE_MD_INTERFACE_MISSING);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(0);
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM);
        getDataIntegrityResultsList();
        assertNumberOfRepositoryEntries(0);
    }

    @Test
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
        assertEquals("WBBDLD05_0000001261206889", dataIntegrityResults.get(0).getSourceTransactionId());
        assertEquals(2, dataIntegrityResults.get(0).getMissingMessagesInEs().size());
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
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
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

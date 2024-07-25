package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.price.PriceReconciliationData;
import com.marksandspencer.extractor.domain.projection.FilteredEventsQueryResultSet;
import com.marksandspencer.extractor.exception.PriceExtractorException;
import com.marksandspencer.extractor.factory.PriceEventReconDataFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.kafka.ksql.PriceFullDocEventPullQuery;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.PriceReconRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.KsqlObject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.junit.jupiter.api.Disabled;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@EmbeddedKafka(topics = {"${kafka.topic}"}, partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PriceEventReconIntegrationTest {

    private final String i0882MessageForI0020 = "sample-i0882-for-i0020.xml";

    @Autowired
    Client client;

    @Autowired
    PriceFullDocEventPullQuery priceFullDocEventPullQuery;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Autowired
    private Listener listener;

    @Value("${kafka.timeout:600000}")
    private int kafkaTimeout;

    @Value("${kafka.topic}")
    private String kafkaTopic;

    @Value("${ksqlDB.i0020i0165EventStream}")
    private String i0020i0165EventStream;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    private PriceReconRepository priceReconRepository;

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

    private List<PriceReconciliationData> priceReconData = new ArrayList<>();

    private KafkaTemplate<DataIntegrityResult, String> template;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public void setUpTestData() throws Exception {
        setupStreamData();
        setupPriceReconData();
    }

    private void setupPriceReconData() throws Exception {
        List<PriceReconciliationData> testPrices = PriceEventReconDataFactory.getPriceReconData();
        priceReconRepository.saveAll(testPrices);
        getPriceReconDataList();
        assertNumberOfReconRepositoryEntries(2);
    }

    private void setupStreamData() {
        List<KsqlObject> rows = PriceEventReconDataFactory.getStreamData();
        CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto(i0020i0165EventStream, row))
                        .toArray(CompletableFuture[]::new)
        ).join();
    }

    @BeforeEach
    public void setUpBeforeTest() {
        template = buildKafkaTemplate();
    }

    @Disabled("IT disabled")
    @Test
    public void shouldSaveDataIntegrityResultWithMissingEvents() throws PriceExtractorException, InterruptedException {
        final String messageFromFile = FileUtils.readFile(i0882MessageForI0020);
        processMessage(kafkaTopic, messageFromFile);
        getDataIntegrityResultsList();
        assertNumberOfIntegrityRepositoryEntries(1);
        assertPriceEventReconData();
    }

    private void assertPriceEventReconData() {
        Set<FilteredEventsQueryResultSet> actualMissingEvents = new HashSet<>(dataIntegrityResults.get(0).getMissingEventsinEs());
        Set<FilteredEventsQueryResultSet> expectedMissingEvents = PriceEventReconDataFactory.getExpectedMissingEvents();
        logger.info("Expected missing events : {}" , expectedMissingEvents);
        assertThat(actualMissingEvents.equals(expectedMissingEvents));
    }

    private void getDataIntegrityResultsList() {
        dataIntegrityResults = dataIntegrityRepository.findAll();
    }

    private void getPriceReconDataList() {
        priceReconData = priceReconRepository.findAll();
    }

    private void assertNumberOfIntegrityRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    private void assertNumberOfReconRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(priceReconData.size()).isEqualTo(expectedEntries);
    }

    protected void processMessage(String topic, String messageFromFile) throws PriceExtractorException, InterruptedException {

        putMessageOnKafka(topic, messageFromFile);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
        Thread.sleep(5000);
    }

    private void putMessageOnKafka(final String topic, final String message) throws PriceExtractorException, InterruptedException {
        Thread.sleep(2000);
        template.send(topic, message);
    }

    @AfterAll
    public void tearDownTestData() {
        dataIntegrityRepository.deleteAll();
        priceReconRepository.deleteAll();
    }

}
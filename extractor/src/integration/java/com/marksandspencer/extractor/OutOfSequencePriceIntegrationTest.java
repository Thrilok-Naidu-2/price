package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.M031RecordFactory;
import com.marksandspencer.extractor.factory.M032RecordFactory;
import com.marksandspencer.extractor.factory.OutOfSequenceOffsetFactory;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.domain.M031;
import com.marksandspencer.utils.middleware.domain.M032;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import com.netflix.hystrix.Hystrix;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=true"})
@DirtiesContext
@ActiveProfiles("test")
public class OutOfSequencePriceIntegrationTest {
    @Autowired
    private Listener listener;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private M031Service m031Service;

    @Autowired
    private M032Service m032Service;

    @Autowired
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

    @Autowired
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

    private static String articleNo = "000000060121084006";

    private final String priceListPriceMessage = "sample-price-out-of-sequence-pricelist.xml";

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic.i0020}")
    private String i0020Topic;

    @Value("${kafka.topic.i0165}")
    private String i0165Topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<Price, String> template;

    final List<String> priceMessage = new ArrayList<>();

    final List<PriceEnums.AssortmentListIndicator> messageTypes = new ArrayList<>();

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchLogLevel", "OFF");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("logstashLogLevel", "INFO");

        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    // Use this when testing in embedded mongo to put values into the lookup collection
    @Before
    public void setUpBeforeTest() {
        prepareM031Service();
        prepareM032Service();
        prepareOffsetData();
        preparePriceData();
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    private void prepareM031Service() {
        final List<M031.M031Record> recordList = new ArrayList<>();
        recordList.add(M031RecordFactory.buildPriceListRecord());
        recordList.add(M031RecordFactory.buildOrganisationRecord());

        m031Service.save(new ArrayList<M031.M031Record>(recordList));
    }

    private void prepareM032Service() {
        M032.M032Record record = M032RecordFactory.buildRecord();
        final List<M032.M032Record> recordList = new ArrayList<>();
        recordList.add(record);

        m032Service.save(new ArrayList<M032.M032Record>(recordList));
    }

    private void preparePriceData() {
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.save(price);
    }

    private void prepareOffsetData()  {
        OutOfSequenceOffset outOfSequenceOffset = OutOfSequenceOffsetFactory.buildOutOfSequenceOffset();
        outOfSequenceOffsetRepository.save(outOfSequenceOffset);
    }

    private void mockOutOfSeqOffsetRepository(final String topic, final OutOfSequenceOffset outOfSequenceOffset) throws Exception {
        when(outOfSequenceOffsetRepository.findOne(topic)).thenReturn(outOfSequenceOffset);
    }

    private void setAssortmentListIndicatorProperty() {
        assortmentListIndicatorConfig.setAssortmentListIndicator(messageTypes);
    }

    @After
    public void teardown() {
        priceRepository.delete(articleNo);
    }

    private void forMessageType(final PriceEnums.AssortmentListIndicator messageType) {
        messageTypes.add(messageType);
    }

    @Test
    public void shouldSaveOutOfSequencePrice() throws Exception {
        forMessageType(PriceEnums.AssortmentListIndicator.MODI);
        setAssortmentListIndicatorProperty();
        addMessageFromFile(priceListPriceMessage);
        processMessage(i0020Topic);
        assertResponseForPriceListPrice();
    }

    @Test
    public void shouldDeleteOutOfSequenceOffsetAfterProcessing() throws Exception {
        final int outOfSequenceMessagesNumber = getOutOfSequenceMessagesNumber();
        forMessageType(PriceEnums.AssortmentListIndicator.MODI);
        setAssortmentListIndicatorProperty();
        addMessageFromFile(priceListPriceMessage);
        processMessage(i0020Topic);
        final int newOutOfSequenceMessagesNumber = getOutOfSequenceMessagesNumber();
        assertThat(newOutOfSequenceMessagesNumber).isEqualTo(outOfSequenceMessagesNumber - 1);
    }

    private void addMessageFromFile(final String message) throws Exception {
        final String messageFromFile = FileUtils.readFile(message);
        priceMessage.add(messageFromFile);
    }

    private void processMessage(String topic) throws Exception {
        for (String messageFromFile:priceMessage) {
            putMessageOnKafka(topic, messageFromFile);
            listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            listener.resetLatch();
            Thread.sleep(5000);
        }
    }

    private void assertResponseForPriceListPrice() {
        final Price expectedPrice = OutOfSequencePriceFactory.getPriceListPrice();
        final Price actualPrice = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expectedPrice, actualPrice);
    }

    private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(expectedPrice, actualPrice);
        assertThat(diff.getChanges()).hasSize(0);
    }

    private int getOutOfSequenceMessagesNumber() {
        final OutOfSequenceOffset outOfSequenceOffset = outOfSequenceOffsetRepository.findOne(OutOfSequenceOffsetFactory.OUT_OF_SEQ_TOPIC);
        return outOfSequenceOffset.getOffset().size();
    }

    private Price findByArticleNo(final String productId) {
        return priceRepository.findByProductId(productId);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);
    }
}

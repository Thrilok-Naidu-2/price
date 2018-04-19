package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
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
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public abstract class AbstractPriceAcceptanceTest {

    @Autowired
    private Listener listener;

    @Autowired
    protected PriceRepository priceRepository;

    @MockBean
    private M031Service m031Service;

    @MockBean
    private M032Service m032Service;

    @MockBean
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.topic.i0020}")
    protected String i0020Topic;

    @Value("${kafka.topic.i0165}")
    protected String i0165Topic;

    @Value("${kafka.topic.i0036}")
    protected String i0036Topic;

    private static String articleNo = "000000060121084006";

    private static String articleNoDIRC = "000000000022335090";

    protected static KafkaTemplate<Price, String> template;

    private static final String SITE_NO_ORGANISATION = "Z200";

    private static final String NODE_ID_ORGANISATION = "1000";

    private static final String SITE_NO_PRICELIST = "Z205";

    private static final String NODE_ID_PRICELIST = "05";

    private static final String SITE_NO_PRICELIST_WHOLESALE = "Z531";

    private static final String NODE_ID_PRICELIST_WHOLESALE = "31";

    final List<PriceEnums.AssortmentListIndicator> messageTypes = new ArrayList<>();

    private final Map<String, List<String>> messages = new HashMap<>();

    private Price expected;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchLogLevel", "OFF");
        System.setProperty("elasticSearchUrl", "");

        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    // Use this when testing in embedded mongo to put values into the lookup collection
    @Before
    public void setUpBeforeTest() throws Exception {
        mockReferenceData();
    }

    @After
    public void teardown() {
        priceRepository.delete(articleNo);
        priceRepository.delete(articleNoDIRC);
    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    private void mockM031(final String siteNo, final String nodeId) throws Exception {
        when(m031Service.getPriceListFromSiteRef(siteNo)).thenReturn(nodeId);
    }

    private void mockM032(final String nodeId, final boolean isInM032) throws Exception {
        when(m032Service.contains(nodeId)).thenReturn(isInM032);
    }

    private void mockAssortmentListIndicator(final List<PriceEnums.AssortmentListIndicator> assortmentListIndicator) {
        when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(assortmentListIndicator);
    }

    protected void addMessageFromFile(final String topic, final String message) throws Exception {
        final String messageFromFile = FileUtils.readFile(message);
        final List<String> topicMessageList = getMessagesToPushForTopic(topic);
        topicMessageList.add(messageFromFile);
        messages.put(topic, topicMessageList);
    }

    protected void processMessages() throws Exception {
        for (final String topic : messages.keySet()) {
            final List<String> messagesForTopic = messages.get(topic);
            for (String messageFromFile : messagesForTopic) {
                putMessageOnKafka(topic, messageFromFile);
                listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
                listener.resetLatch();
                Thread.sleep(5000);
            }
        }
    }

    private List<String> getMessagesToPushForTopic(final String topic) {
        final List<String> topicMessageList = messages.get(topic);
        return topicMessageList == null ? new ArrayList<>() : topicMessageList;
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);
    }

    private void mockReferenceData() throws Exception {
        mockOrganisationReferenceData();
        mockPriceListReferenceData();
        forMessageType(PriceEnums.AssortmentListIndicator.MODI);
    }

    protected void forMessageType(final PriceEnums.AssortmentListIndicator messageType) {
        messageTypes.add(messageType);
        when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(messageTypes);
    }

    protected Price findByArticleNo(final String productId) {
        return priceRepository.findByProductId(productId);
    }

    protected void expect(final Price price) {
        expected = price;
    }

    protected void assertActualIsExpected() {
        final Price actual = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expected, actual);
    }

    private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(expectedPrice, actualPrice);
        assertThat(diff.getChanges()).hasSize(0);
    }

    private void mockOrganisationReferenceData() throws Exception {
        mockM031(SITE_NO_ORGANISATION, NODE_ID_ORGANISATION);
        mockM032(NODE_ID_ORGANISATION, true);
    }

    private void mockPriceListReferenceData() throws Exception {
        mockM031(SITE_NO_PRICELIST, NODE_ID_PRICELIST);
        mockM032(NODE_ID_PRICELIST, false);
        mockM031(SITE_NO_PRICELIST_WHOLESALE, NODE_ID_PRICELIST_WHOLESALE);
        mockM032(NODE_ID_PRICELIST_WHOLESALE, false);
    }
}

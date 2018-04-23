package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import com.netflix.hystrix.Hystrix;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Ignore;
import org.junit.Test;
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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=true"})
@DirtiesContext
public class OutOfSequencePriceAcceptanceTest {

    @Autowired
    private Listener listener;

    @Autowired
    private PriceRepository priceRepository;

    @MockBean
    private M031Service m031Service;

    @MockBean
    private M032Service m032Service;

    @Autowired
    private PriceRepositoryImpl priceRepositoryImpl;

    @MockBean
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

    @MockBean
    private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

    private static String articleNo = "000000060121084006";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST = "sample-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING = "out-of-sequence-same_dates_different_price-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_DIFF_LAST_UPDATED_DATES_AS_EXISTING = "out-of-sequence-different-last-updated_dates-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING = "out-of-sequence-with-same-date-range-as-existing-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE = "out-of-sequence-earlier-dates-with-different-date-range-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_FROM_DATE_EARLIER_THAN_EXISTING = "out-of-sequence-dates-with-from_date_earlier_than_existing-pricelist.xml";

    private static final String SITE_NO_ORGANISATION = "Z200";

    private static final String NODE_ID_ORGANISATION = "1000";

    private static final String SITE_NO_PRICELIST = "Z205";

    private static final String NODE_ID_PRICELIST = "05";

    private static final String OUT_OF_SEQ_TOPIC = "I0020";

    private static final String OUT_OF_SEQ_OFFSET = "0";

    private static final String MODI = "MODI";

    private static final int OUT_OF_SEQUENCE_OFFSETS = 100;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);


    @Value("${kafka.topic.i0020}")
    private String i0020Topic;

    @Value("${kafka.topic.i0165}")
    private String i0165Topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<Price, String> template;

    private List<String> priceListMessageList = null;

    final List<PriceEnums.AssortmentListIndicator> messageTypes = new ArrayList<>();

    private Price expected;

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    /*
    All the tests use the existing price with the below sample data:
    22 Feb
    £10 22 - 23 Feb
    £20 23 - 24 Feb
    £30 24 - 28 Feb
    £32 28 - 01 Mar
    £33 01 - 05 Mar

    05 Mar
    £28 05 - 06 Mar
    £38 06 - EOT
    */

    // Use this when testing in embedded mongo to put values into the lookup collection
    @Before
    public void setUpBeforeTest() throws Exception {
        priceListMessageList = new ArrayList<>();
        mockReferenceData();
    }

    @After
    public void teardown() {
        priceRepository.delete(articleNo);
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.delete(price);

    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
    }

    private void forMessageType(final PriceEnums.AssortmentListIndicator messageType) {
        messageTypes.add(messageType);
        mockAssortmentListIndicator(messageTypes);
    }

    private void mockAssortmentListIndicator(final List<PriceEnums.AssortmentListIndicator> assortmentListIndicator) {
        when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(assortmentListIndicator);
    }


    /*
	Out of sequence Price:
	24 Feb
	£25 24 - 25 Feb

	£26 25 - 26 Feb

	£27 26 - 28 Feb

	£28 28 - 02 Mar

	£30 02 - 05 Mar

	£31 05 - 07 Mar

	£35 07 - EOT
	 */
    @Test
    public void shouldSaveOutOfSequencePrice() throws Exception {
        mockOffsetData();
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(OutOfSequencePriceFactory.getPriceListPrice());
        assertActualIsExpected();
    }

//    @Test
//    public void shouldSaveOutOfSequencePriceWithFromDateEarlierThanExisting() throws Exception {
//        priceListMessageList = new ArrayList<>();
//        addMessageFromFile(FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST, priceListMessageList);
//        processMessage(i0020Topic, priceListMessageList);
//        expect(PriceFactory.getPriceListPrice());
//        assertActualIsExpected();
//    }

    /*
	Out of sequence price :
	validFrom: 2018-02-22 validTo: 2018-02-23 lastUpdated=2018-02-21T07:01:13Z
	 */
    @Test
    @Ignore
    public void testOutOfSequenceMessagesWithSameLastUpdatedDatesAsExisting() throws Exception {
        mockOffsetData();
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(OutOfSequencePriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

//    /*
//	Out of sequence price :
//	validFrom: 2018-02-24 validTo: 2018-02-28 lastUpdated=2018-02-24T07:01:13Z
//	 */
//    @Test
//    public void shouldSaveOutOfSequenceMessagesWithLastUpdatedDifferentThanExisting() throws Exception {
//        priceListMessageList = new ArrayList<>();
//        // addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
//        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_DIFF_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
//        processMessage(i0020Topic, priceListMessageList);
//        expect(PriceFactory.getPriceListWithDifferentLastUpdatedDatesAsExistingPrice());
//        assertActualIsExpected();
//    }

    /*
	Out of sequence price :
	validFrom: 2018-02-24 validTo: 2018-02-28 lastUpdated=2018-02021T07:01:13Z
	 */
    @Test
    public void shouldNotSaveOutOfSequencePriceInTheSameDateRangeAsExisting() throws Exception {
        mockOffsetData();
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(OutOfSequencePriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    /*
	Out of sequence price :
	validFrom: 2018-02-24 validTo: 2018-02-27 lastUpdated=2018-02021T07:01:13Z
	 */
    @Test
    public void shouldNotSaveOutOfSequencePriceWithDifferentDateRangeAsExisting() throws Exception {
        mockOffsetData();
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(OutOfSequencePriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldNotProcessInSequenceMessage() throws Exception {
        // TODO This should be cleaned up
        mockEmptyOffsetData();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    private void mockReferenceData() throws Exception {
        mockOrganisationReferenceData();
        mockPriceListReferenceData();
        mockPriceData();
        forMessageType(PriceEnums.AssortmentListIndicator.MODI);
    }

    private void mockOrganisationReferenceData() throws Exception {
        mockM031(SITE_NO_ORGANISATION, NODE_ID_ORGANISATION);
        mockM032(NODE_ID_ORGANISATION, true);
    }

    private void mockOffsetData() throws Exception {
        OutOfSequenceOffset outOfSequenceOffset = new OutOfSequenceOffset();
        outOfSequenceOffset.setTopic(OUT_OF_SEQ_TOPIC);
        List<String> offsetList = new ArrayList<>();
        // Offsets of messages from tests in this class persist across tests,
        // so need to be able to process all those messages as out of sequence.
        for (int i = 0; i < OUT_OF_SEQUENCE_OFFSETS; i++) {
            offsetList.add(i + "");
        }
        outOfSequenceOffset.setOffset(offsetList);
        mockOutOfSeqOffsetRepository(OUT_OF_SEQ_TOPIC, outOfSequenceOffset);
    }

    private void mockEmptyOffsetData() throws Exception {
        OutOfSequenceOffset outOfSequenceOffset = new OutOfSequenceOffset();
        outOfSequenceOffset.setTopic(OUT_OF_SEQ_TOPIC);
        List<String> offsetList = new ArrayList<>();
        outOfSequenceOffset.setOffset(offsetList);
        mockOutOfSeqOffsetRepository(OUT_OF_SEQ_TOPIC, outOfSequenceOffset);
    }

    private void mockPriceData() {
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.save(price);
    }

    private void mockPriceListReferenceData() throws Exception {
        mockM031(SITE_NO_PRICELIST, NODE_ID_PRICELIST);
        mockM032(NODE_ID_PRICELIST, false);
    }

    private void mockM031(final String siteNo, final String nodeId) throws Exception {
        when(m031Service.getPriceListFromSiteRef(siteNo)).thenReturn(nodeId);
    }

    private void mockM032(final String nodeId, final boolean isInM032) throws Exception {
        when(m032Service.contains(nodeId)).thenReturn(isInM032);
    }

    private void mockOutOfSeqOffsetRepository(final String topic, final OutOfSequenceOffset outOfSequenceOffset) throws Exception {
        when(outOfSequenceOffsetRepository.findOne(topic)).thenReturn(outOfSequenceOffset);
    }

    private void addMessageFromFile(final String message, List<String> messageList) throws Exception {
        final String messageFromFile = FileUtils.readFile(message);
        messageList.add(messageFromFile);
    }

    private void processMessage(String topic, List<String> messageList) throws Exception {
        for (String messageFromFile : messageList) {
            putMessageOnKafka(topic, messageFromFile);
            listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            listener.resetLatch();
            Thread.sleep(5000);
        }
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);
    }

    private void assertActualIsExpected() {
        final Price actual = findByArticleNo(articleNo);
        Assert.assertEquals(expected.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrencyList().get(0).getPriceInfoList().size(), actual.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrencyList().get(0).getPriceInfoList().size());
        Assert.assertEquals(expected, actual);
    }

    private Price findByArticleNo(final String productId) {
        return priceRepository.findByProductId(productId);
    }

    private void expect(final Price price) {
        expected = price;
    }

}

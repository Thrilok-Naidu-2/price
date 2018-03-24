package com.marksandspencer.processor;

import com.marksandspencer.processor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.processor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.processor.domain.persistence.PriceByCurrency;
import com.marksandspencer.processor.domain.persistence.PriceEnums;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.processor.domain.persistence.PriceInfo;
import com.marksandspencer.processor.factory.PriceFactory;
import com.marksandspencer.processor.kafka.Listener;
import com.marksandspencer.processor.repository.OutOfSequenceOffsetRepository;
import com.marksandspencer.processor.repository.PriceRepository;
import com.marksandspencer.processor.repository.impl.PriceRepositoryImpl;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import com.marksandspencer.processor.domain.persistence.Price;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class PriceAcceptanceTest {

    public static final String CREATION_DATE = "2018-02-22T10:44:40.000Z";

    @Autowired
	private Listener listener;

	@Autowired
	private PriceRepository priceRepository;

	@MockBean
	private M031Service m031Service;

    @MockBean
	private M032Service m032Service;

	@Autowired
    private  PriceRepositoryImpl priceRepositoryImpl;

	@MockBean
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

	@MockBean
	private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

	private static String articleNo = "000000060121084006";

	private static String articleNoDIRC = "000000000022335090";

	private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST = "sample-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING = "out-of-sequence-same_dates_different_price-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_DIFF_LAST_UPDATED_DATES_AS_EXISTING = "out-of-sequence-different-last-updated_dates-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING = "out-of-sequence-with-same-date-range-as-existing-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE = "out-of-sequence-earlier-dates-with-different-date-range-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_FROM_DATE_EARLIER_THAN_EXISTING = "out-of-sequence-dates-with-from_date_earlier_than_existing-pricelist.xml";

    private static final String SITE_NO_ORGANISATION = "Z205";

	private static final String NODE_ID_ORGANISATION = "1000";

	private static final String SITE_NO_PRICELIST = "Z200";

	private static final String NODE_ID_PRICELIST = "05";

    private static final String OUT_OF_SEQ_TOPIC = "I0020";

    private static final String OUT_OF_SEQ_OFFSET = "0";

    private static final String LEVEL = "PRICELIST";

    private static final String MODI = "MODI";

	private static final String CURRENCY = "GBP";

    private static final int UNIT_QTY = 1;

    private static final String UNIT_PRICE = "EA";

    private static final boolean MARK_DOWN_INDICATOR = false;

    private static final String CONDITION_TYPE = "RETAIL";

    private static final String CONDITION_TYPE_SAP = "VKP0";

    private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";



    @ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);


	@Value("${kafka.i0020.topic}")
	private String i0020Topic;

	@Value("${kafka.i0165.topic}")
	private String i0165Topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	private static KafkaTemplate<Price, String> template;

	private List<String> priceListMessageList = null;

	final List<String> messageTypes = new ArrayList<>();

	private Price expected;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	// Use this when testing in embedded mongo to put values into the lookup collection
	@Before
	public void setUpBeforeTest() throws Exception {
        priceListMessageList = new ArrayList<>();
		mockReferenceData();
	}

	@After
	public void teardown() {
	    priceRepository.delete(articleNo);
		//priceRepository.delete(articleNoDIRC);
	}

	private void forMessageType(final String messageType) {
		messageTypes.add(messageType);
	}

    @Test
    public void testOutOfSequenceMessagesWithSameLastUpdatedDatesAsExisting() throws Exception {
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
        priceRepository.findByProductId(articleNo);
        processMessage(i0020Topic, priceListMessageList);
        expect(PriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequencePrice() throws Exception {
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(PriceFactory.getPriceListPrice());
        assertActualIsExpected();
    }


    @Test
    public void shouldSaveOutOfSequenceMessagesWithLastUpdatedDifferentThanExisting() throws Exception {
        priceListMessageList = new ArrayList<>();
       // addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_DIFF_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(PriceFactory.getPriceListWithDifferentLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldNotSaveOutOfSequencePriceInTheSameDateRangeAsExisting() throws Exception {
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(PriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldNotSaveOutOfSequencePriceWithDifferentDateRangeAsExisting() throws Exception {
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(PriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequencePriceWithFromDateEarlierThanExisting() throws Exception {
        priceListMessageList = new ArrayList<>();
        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_FROM_DATE_EARLIER_THAN_EXISTING, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
        expect(PriceFactory.getPriceListWithFromDateEarlierThanExistingPrice());
        assertActualIsExpected();
    }

    private void mockReferenceData() throws Exception {
		mockOrganisationReferenceData();
		mockPriceListReferenceData();
        mockOffsetData();
        mockPriceData();
        forMessageType(MODI);
	}

	private void mockOrganisationReferenceData() throws Exception {
		mockM031(SITE_NO_ORGANISATION, NODE_ID_ORGANISATION);
		mockM032(NODE_ID_ORGANISATION, true);
	}

    private void mockOffsetData() throws Exception {
        OutOfSequenceOffset outOfSequenceOffset = new OutOfSequenceOffset();
        outOfSequenceOffset.setTopic(OUT_OF_SEQ_TOPIC);
        List<String> offsetList = new ArrayList<>();
        offsetList.add(OUT_OF_SEQ_OFFSET);
        outOfSequenceOffset.setOffset(offsetList);
        mockOutOfSeqOffsetRepository(OUT_OF_SEQ_TOPIC, outOfSequenceOffset);
    }


    private void mockPriceData() {
        Price price = PriceFactory.buildExistingPrice();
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
		for (String messageFromFile:messageList) {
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
		Assert.assertEquals(expected.getPriceHierarchies().get(0).getPriceInfoList().size(), actual.getPriceHierarchies().get(0).getPriceInfoList().size());
	}

	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

	private void expect(final Price price) {
		expected = price;
	}

}

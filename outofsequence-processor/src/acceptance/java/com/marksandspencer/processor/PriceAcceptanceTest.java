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

	final List<String> priceListMessageList = new ArrayList<>();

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
		mockReferenceData();
	}

	@After
	public void teardown() {
	    priceRepository.delete(articleNo);
		priceRepository.delete(articleNoDIRC);
	}

	private void forMessageType(final String messageType) {
		messageTypes.add(messageType);
	}


	@Test
	public void shouldSaveOutOfSequencePrice_PriceList() throws Exception {

        addMessageFromFile(FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
		expect(PriceFactory.getPriceListPrice());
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


    private void mockPriceData() throws Exception {
        Price price = new Price();
        price.setProductId(articleNo);
        price.setCreatedTimeStamp(Instant.parse("2018-03-05T07:01:13Z"));
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setLevel(PriceEnums.Level.fromValue(LEVEL));
        priceHierarchy.setNodeId(NODE_ID_PRICELIST);
        List<PriceInfo> priceInfoList = new ArrayList<>();
        PriceInfo priceInfo = createPriceInfo("2018-02-22", "2018-02-23", CREATION_DATE, "10");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-02-23", "2018-02-24", CREATION_DATE, "20");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-02-24", "2018-02-28", CREATION_DATE, "30");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-02-28", "2018-03-01", CREATION_DATE, "32");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-03-01", "2018-03-05", CREATION_DATE, "33");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-03-05", "2018-03-06", "2018-03-05T07:01:13.000Z", "28");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-03-06", "9999-12-31", "2018-03-05T07:01:13.000Z", "38");
        priceInfoList.add(priceInfo);
        priceHierarchy.setPriceInfoList(priceInfoList);
        priceHierarchies.add(priceHierarchy);
        price.setPriceHierarchies(priceHierarchies);
        priceRepository.save(price);
    }

    private PriceInfo createPriceInfo(String fromDate, String toDate, String creationDate, String amount) {
        PriceInfo priceInfo = new PriceInfo();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        priceInfo.setValidFrom(LocalDate.parse(fromDate, formatter));
        priceInfo.setValidTo(LocalDate.parse(toDate, formatter));
        priceInfo.setLastUpdated(Instant.parse(creationDate));
        priceInfo.setMessageId(MESSAGE_ID);
        priceInfo.setUnitOfPrice(PriceEnums.UnitOfPrice.fromValue(UNIT_PRICE));
        priceInfo.setMarkdownIndicator(MARK_DOWN_INDICATOR);
        priceInfo.setConditionType(PriceEnums.ConditionType.fromValue(CONDITION_TYPE));
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.fromValue(CONDITION_TYPE_SAP));
        List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
        PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setAmount(new BigDecimal(amount));
        priceByCurrency.setCurrency(CURRENCY);
        priceByCurrency.setUnitQty(UNIT_QTY);
        priceByCurrencyList.add(priceByCurrency);
        priceInfo.setPriceByCurrencyList(priceByCurrencyList);
        return priceInfo;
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

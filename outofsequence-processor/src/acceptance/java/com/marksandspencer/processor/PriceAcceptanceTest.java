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
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Spy;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class PriceAcceptanceTest {

	@Autowired
	private Listener listener;

	@Autowired
	private PriceRepository priceRepository;

	@MockBean
	private M031Service m031Service;

    @MockBean
	private M032Service m032Service;

//	@MockBean
//    private PriceRepository priceRepository;

	@Autowired
    private  PriceRepositoryImpl priceRepositoryImpl;

	@Spy
    private  PriceRepositoryImpl spyPriceRepositoryImpl;


    @MockBean
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

	@MockBean
	private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

	private static String articleNo = "000000060121084006";

	private static String articleNoDIRC = "000000000022335090";

	private static final String FILENAME_PRICES_PRICELIST = "sample-price-pricelist.xml";

	private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST = "sample-price-out-of-sequence-pricelist.xml";

	private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1 = "sample-price-out-of-sequence-pricelist1.xml";

	private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST2 = "sample-price-out-of-sequence-pricelist2.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_TEST = "sample-price-out-of-sequence-pricelist_stagetest.xml";

    private static final String FILENAME_PRICES_PRICELIST_OLD = "sample-price-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_MULTIPLE_UOM = "sample-price-pricelist-multiple-uom.xml";

	private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES = "sample-price-mainchain-multiple-currencies.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_STORE = "store-price-multiple-currencies.xml";

	private static final String FILENAME_PRICES_PRICELIST_FUTURE_RECORDS = "sample-price-pricelist-future-records.xml";

	private static final String FILENAME_PRICES_PRICELIST_TPR = "sample-price-pricelist-TPR.xml";

	private static final String FILENAME_PRICES_ORGANISATION_OLD = "sample-price-organisation-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_PAST_CURRENT_FUTURE = "sample-price-pricelist-current-future.xml";

	private static final String FILENAME_PRICES_DIRC = "sample-price-dirc.xml";

	private static final String FILENAME_PRICES_STORE = "sample-price-store.xml";

	private static final String FILENAME_PRICES_EMPTY = "empty-price.xml";

	private static final String SITE_NO_ORGANISATION = "Z205";

	private static final String NODE_ID_ORGANISATION = "1000";

	private static final String SITE_NO_PRICELIST = "Z200";

	private static final String NODE_ID_PRICELIST = "05";

    private static final String OUT_OF_SEQ_TOPIC = "I0020";

    private static final String OUT_OF_SEQ_OFFSET = "0";

    private static final String LEVEL = "PRICELIST";

    private static final String MODI = "MODI";

	private static final String DIRC = "DIRC";

	private static final String CURRENCY = "GBP";

    private static final int UNIT_QTY = 1;

    private static final String UNIT_PRICE = "EA";

    private static final boolean MARK_DOWN_INDICATOR = false;

    private static final String CONDITION_TYPE = "RETAIL";

    private static final String CONDITION_TYPE_SAP = "VKP0";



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

	final List<String> storePricemessageList = new ArrayList<>();

	final List<String> organisationPriceMessageList = new ArrayList<>();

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
	//	priceRepository.delete(articleNo);
		//priceRepository.delete(articleNoDIRC);
	}

	private void forMessageType(final String messageType) {
		messageTypes.add(messageType);
	}


	@Test
	public void shouldSaveOutOfSequencePrice_PriceList() throws Exception {

        addMessageFromFile(FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST2, priceListMessageList);
        processMessage(i0020Topic, priceListMessageList);
		expect(PriceFactory.getPriceListPrice());
		assertActualIsExpected();
	}

    @Test
    public void shouldSaveOutOfSequencePrice_stage_PriceList() throws Exception {

        addMessageFromFile(FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_TEST, priceListMessageList);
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
        PriceInfo priceInfo = createPriceInfo("2018-02-22", "2018-02-23", "2018-02-22T10:44:40.000Z", "10");
        priceInfoList.add(priceInfo);
      //  priceInfo = createPriceInfo("2018-02-22", "2018-02-23", "2018-02-22T10:44:40.000Z", "10");
       // priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-02-23", "2018-02-24", "2018-02-22T10:44:40.000Z", "20");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-02-24", "2018-02-28", "2018-02-22T10:44:40.000Z", "30");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-02-28", "2018-03-01", "2018-02-22T10:44:40.000Z", "32");
        priceInfoList.add(priceInfo);
        priceInfo = createPriceInfo("2018-03-01", "2018-03-05", "2018-02-22T10:44:40.000Z", "33");
        priceInfoList.add(priceInfo);
//        priceInfo = createPriceInfo("2018-02-24", "2018-02-25", "2018-02-24", "25");
//        priceInfoList.add(priceInfo);
//        priceInfo = createPriceInfo("2018-02-25", "2018-02-26", "2018-02-24", "26");
//        priceInfoList.add(priceInfo);
//        priceInfo = createPriceInfo("2018-02-26", "2018-02-28", "2018-02-24", "27");
//        priceInfoList.add(priceInfo);
//        priceInfo = createPriceInfo("2018-02-28", "2018-03-02", "2018-02-24", "28");
//        priceInfoList.add(priceInfo);
//        priceInfo = createPriceInfo("2018-03-02", "2018-03-05", "2018-02-24", "30");
//        priceInfoList.add(priceInfo);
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
        priceInfo.setCreationDate(Instant.parse(creationDate));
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

    private void mockPriceRepository(final String articleNo, final Price price) throws Exception {
       // when(priceRepository.findByProductId(articleNo)).thenReturn(price);
     //   doCallRealMethod().when(priceRepositoryImpl).updateHierarchy(price);

        //  doCallRealMethod().when(priceRepository).delete(articleNo);
    }

	private void mockAssortmentListIndicator(final List<String> assortmentListIndicator) {
		when(assortmentListIndicatorConfig.getAssortmentListIndicator()).thenReturn(assortmentListIndicator);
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
		System.out.println("CREATED DATE **** "+ actual.getPriceHierarchies().get(0).getPriceInfoList().get(0).getCreationDate());
		Assert.assertEquals(expected.getPriceHierarchies().get(0).getPriceInfoList().size(), actual.getPriceHierarchies().get(0).getPriceInfoList().size());
	}

	private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPrice, actualPrice);
		assertThat(diff.getChanges()).hasSize(0);
	}


	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

	private void expect(final Price price) {
		expected = price;
	}

}

package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.factory.PriceValues;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
@DirtiesContext
public class PriceAcceptanceTest {

	@Autowired
	private Listener listener;

	@Autowired
	private PriceRepository priceRepository;

	@MockBean
	private M031Service m031Service;

	@MockBean
	private M032Service m032Service;

	@MockBean
	private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

	private static String articleNo = "000000060121084006";

	private static String articleNoDIRC = "000000000022335090";

	private static final String FILENAME_PRICES_PRICELIST = "sample-price-pricelist.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST = "sample-price-dirc-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST = "sample-price-modi-pricelist.xml";

	private static final String FILENAME_PRICES_MODI_PRICELIST2 = "sample-price-modi-pricelist2.xml";

	private static final String FILENAME_PRICES_DIRC_PRICELIST2 = "sample-price-dirc-pricelist1.xml";

	private static final String FILENAME_PRICES_PRICELIST_OOS = "sample-price-pricelist-outofseq.xml";

	private static final String FILENAME_PRICES_PRICELIST_OLD = "sample-price-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_MULTIPLE_UOM = "sample-price-pricelist-multiple-uom.xml";

	private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES = "sample-price-mainchain-multiple-currencies.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE = "sample-price-pricelist-multiple-currencies_samedaterange.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE1 = "sample-price-pricelist-multiple-currencies_samedaterange1.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE2 = "sample-price-pricelist-multiple-currencies_samedaterange2.xml";

	private static final String FILENAME_PRICES_MULTIPLE_PRICES_STORE = "store-price-multiple-currencies.xml";

	private static final String FILENAME_PRICES_PRICELIST_FUTURE_RECORDS = "sample-price-pricelist-future-records.xml";

	private static final String FILENAME_PRICES_PRICELIST_TPR = "sample-price-pricelist-TPR.xml";

	private static final String FILENAME_PRICES_ORGANISATION_OLD = "sample-price-organisation-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_PAST_CURRENT_FUTURE = "sample-price-pricelist-current-future.xml";

	private static final String FILENAME_PRICES_DIRC = "sample-price-dirc.xml";

	private static final String FILENAME_PRICES_STORE = "sample-price-store.xml";

	private static final String FILENAME_PRICES_EMPTY = "empty-price.xml";

	private static final String FILENAME_PRICES_KGM_UOM = "sample-price-kgm-uom.xml";

	private static final String FILENAME_PRICES_EA_UOM = "sample-price-ea-uom.xml";

	private static final String FILENAME_PRICES_KGM_UOM_CW_UNIT_TYPE_CODE = "sample-price-kgm-uom-cw-unit-type-code.xml";

	private static final String FILENAME_PRICES_EA_UOM_CW_UNIT_TYPE_CODE = "sample-price-ea-uom-cw-unit-type-code.xml";

	private static final String FILENAME_PRICES_EA_UOM_SL_UNIT_TYPE_CODE = "sample-price-ea-uom-sl-unit-type-code.xml";

	private static final String FILENAME_PRICES_KGM_EA_UOM = "sample-price-ea-and-kgm-uom-cw-unit-type.xml";

	private static final String FILENAME_PRICES_WHOLESALE = "sample-price-wholesale.xml";

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	@Value("${kafka.topic.i0020}")
	private String i0020Topic;

	@Value("${kafka.topic.i0165}")
	private String i0165Topic;

	@Value("${kafka.topic.i0036}")
	private String i0036Topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	private static KafkaTemplate<Price, String> template;

	final List<String> priceListMessageList = new ArrayList<>();

	final List<String> storePricemessageList = new ArrayList<>();

	final List<String> organisationPriceMessageList = new ArrayList<>();

	final List<PriceEnums.AssortmentListIndicator> messageTypes = new ArrayList<>();

	private Price expected;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchLogLevel", "OFF");
		System.setProperty("elasticSearchUrl", "");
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

	private void forMessageType(final PriceEnums.AssortmentListIndicator messageType) {
		messageTypes.add(messageType);
		mockAssortmentListIndicator(messageTypes);
	}

	@Test
	public void shouldSavePrice_PriceList() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceListPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_PriceListOrganisation() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_ORGANISATION, organisationPriceMessageList);

		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0020Topic, organisationPriceMessageList);

		expect(PriceFactory.getPriceListAndOrganisationPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircAndModiPrice() throws Exception {
		addMessageFromFile(FILENAME_PRICES_DIRC_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_MODI_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_MODI_PRICELIST2, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		expect(PriceFactory.getPriceWithDircAndModi());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveModiAndDircPrice() throws Exception {
		addMessageFromFile(FILENAME_PRICES_MODI_PRICELIST2, priceListMessageList);
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(FILENAME_PRICES_DIRC_PRICELIST2, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		expect(PriceFactory.getPriceWithDircModiAndDirc());
		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircModiAndDircPrice() throws Exception {
		addMessageFromFile(FILENAME_PRICES_DIRC_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_MODI_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_MODI_PRICELIST2, priceListMessageList);
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(FILENAME_PRICES_DIRC_PRICELIST2, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		expect(PriceFactory.getPriceWithDircModiAndDirc());
		assertActualIsExpected();
	}

	@Test
	public void shouldNotSaveOutofSequencePrice() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST_OOS, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceListPrice());

		assertActualIsExpected();
	}

	@Test
	public void testMessagesWithMainchainAndMultipleCurrencies() throws Exception {
		addMessageFromFile(FILENAME_PRICES_MULTIPLE_PRICES, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainAndMultipleCurrencies();
	}

	@Test
	public void testMessagesWithMultipleCurrenciesInSameDateRange() throws Exception {
		addMessageFromFile(FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE1, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_MULTIPLE_PRICES_SAME_DATE_RANGE2, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForMultipleCurrenciesInSameDateRange();
	}

	@Test
	public void shouldSavePrice_PriceList_PastAndFuture() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST_MULTIPLE_UOM, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST_FUTURE_RECORDS, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceWithPriceListHierarchyTypeAndPastAndFutureDates());

		assertActualIsExpected();
	}

	@Test
	public void shouldNotSavePrice_OutOfSequence() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST_OLD, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceListPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldNotSavePrice_Duplicate() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceListPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrices_PriceListOldOrganisation() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_ORGANISATION_OLD, organisationPriceMessageList);
		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0020Topic, organisationPriceMessageList);

		expect(PriceFactory.getPriceListAndOutOfSequenceOrganisationPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrices_PriceListTpr() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST_TPR, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceListPriceWithTpr());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrices_PriceList_UpdatePriceStartDateWithCurrentTimestamp() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST_PAST_CURRENT_FUTURE, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceListPriceWithCurrentAndFutureDatedRecords());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_Store() throws Exception {
		addMessageFromFile(FILENAME_PRICES_STORE, storePricemessageList);
		processMessage(i0165Topic, storePricemessageList);

		expect(PriceFactory.getStorePrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePrice_PriceListStore() throws Exception {
		addMessageFromFile(FILENAME_PRICES_STORE, storePricemessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);

		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0165Topic, storePricemessageList);

		expect(PriceFactory.getStorePriceAndPriceList());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveDircMessage() throws Exception {
		forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_DIRC, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForDirc();
	}

	@Test
	public void shouldSaveStorePriceMessageWithMultipleCurrencies() throws Exception {
		addMessageFromFile(FILENAME_PRICES_MULTIPLE_PRICES_STORE, storePricemessageList);
		processMessage(i0165Topic, storePricemessageList);

		assertResponseForStorePriceWithMultipleCurrencies();
	}

	@Test
	public void shouldSavePrice_Organisation() throws Exception {
		addMessageFromFile(FILENAME_PRICES_ORGANISATION, organisationPriceMessageList);
		processMessage(i0020Topic, organisationPriceMessageList);

		expect(PriceFactory.getOrganisationPrice());

		assertActualIsExpected();
	}

	@Test
	public void shouldIgnoreEmptyPriceAndSaveNextPrice() throws Exception {
		addMessageFromFile(FILENAME_PRICES_EMPTY, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForEmptyPrice();
	}

	@Test
	public void shouldSavePriceWithKgmUom() throws Exception {
		addMessageFromFile(FILENAME_PRICES_KGM_UOM, priceListMessageList);

		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true));

		assertActualIsExpected();

	}

	@Test
	public void shouldSavePriceWithEaUom() throws Exception {
		addMessageFromFile(FILENAME_PRICES_EA_UOM, priceListMessageList);

		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true));

		assertActualIsExpected();

	}

	@Test
	public void shouldSavePriceWithKgmAndEaUom() throws Exception {
		addMessageFromFile(FILENAME_PRICES_KGM_EA_UOM, priceListMessageList);

		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceWithEaAndKgmUoms());

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveKgmPriceAsActiveWithUnitTypeCodeCw() throws Exception {
		addMessageFromFile(FILENAME_PRICES_KGM_UOM_CW_UNIT_TYPE_CODE, priceListMessageList);

		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.KGM, true));

		assertActualIsExpected();

	}

	@Test
	public void shouldSaveEaPriceAsInactiveWithUnitTypeCodeCw() throws Exception {
		addMessageFromFile(FILENAME_PRICES_EA_UOM_CW_UNIT_TYPE_CODE, priceListMessageList);

		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, false));

		assertActualIsExpected();
	}

	@Test
	public void shouldSavePriceWithBaseUomWithUnitTypeCodeSl() throws Exception {
		addMessageFromFile(FILENAME_PRICES_EA_UOM_SL_UNIT_TYPE_CODE, priceListMessageList);

		processMessage(i0020Topic, priceListMessageList);

		expect(PriceFactory.getPriceWithUom(PriceEnums.UnitOfPrice.EA, true));

		assertActualIsExpected();
	}

	@Test
	public void shouldSaveWholesalePrice() throws Exception {
		addMessageFromFile(FILENAME_PRICES_WHOLESALE, priceListMessageList);

		processMessage(i0036Topic, priceListMessageList);

		expect(PriceFactory.getWholesalePriceListPrice());

		assertActualIsExpected();
	}

	private void assertResponseForDircAndModiMessage() {
		final Price expectedPrice = PriceFactory.getPriceWithDircAndModi();
		final Price actualPrice = findByArticleNo(articleNoDIRC);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFullPriceWithMainChainAndMultipleCurrencies() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainAndMultipleCurrencies();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForMultipleCurrenciesInSameDateRange() {
		final Price expectedPrice = PriceFactory.getPriceWithMultipleCurrenciesInSameDateRange();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void mockReferenceData() throws Exception {
		mockOrganisationReferenceData();
		mockPriceListReferenceData();
		forMessageType(PriceEnums.AssortmentListIndicator.MODI);
	}

	private void mockOrganisationReferenceData() throws Exception {
		mockM031(PriceValues.SITE_REFERENCE_ORGANISATION, PriceValues.NODE_ID_ORGANISATION);
		mockM032(PriceValues.NODE_ID_ORGANISATION, true);
	}

	private void mockPriceListReferenceData() throws Exception {
		mockM031(PriceValues.SITE_REFERENCE_PRICE_LIST, PriceValues.NODE_ID_PRICE_LIST);
		mockM032(PriceValues.NODE_ID_PRICE_LIST, false);
		mockM031(PriceValues.SITE_REFERENCE_PRICE_LIST_WHOLESALE, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE);
		mockM032(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, false);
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
		assertObjectsHaveSameData(expected, actual);
	}

	private void assertResponseForStorePriceWithMultipleCurrencies() {
		final Price expectedPrice = PriceFactory.getStorePriceWithMultipleCurrencies();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForDirc() {
		final Price expectedPrice = PriceFactory.getPriceWithDirc();
		final Price actualPrice = findByArticleNo(articleNoDIRC);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPrice, actualPrice);
		assertThat(diff.getChanges()).hasSize(0);
	}

	private void assertResponseForEmptyPrice() {
		final Price expected = PriceFactory.getPriceWithMainChainSite();
		final Price actual = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expected, actual);
	}

	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

	private void expect(final Price price) {
		expected = price;
	}

}

package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.junit.After;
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
public class PriceAcceptanceTest {

	@Autowired
	private Listener listener;

	@Autowired
	private PriceRepository priceRepository;

	@MockBean
	private M031Service m031Service;

	@MockBean
	private M032Service m032Service;

	private static String articleNo = "000000060121084006";

	private static final String FILENAME_PRICES_PRICELIST = "sample-price.xml";

	private static final String FILENAME_PRICES_PRICELIST_OLD = "sample-price-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_MULTIPLE_UOM = "sample-price-pricelist.xml";

	private static final String FILENAME_PRICES_ORGANISATION = "sample-price-organisation.xml";

	private static final String FILENAME_PRICES_PRICELIST_FUTURE_RECORDS = "sample-price-pricelist-future-records.xml";

	private static final String FILENAME_PRICES_PRICELIST_TPR = "sample-price-pricelist-TPR.xml";

	private static final String FILENAME_PRICES_ORGANISATION_OLD = "sample-price-organisation-old.xml";

	private static final String FILENAME_PRICES_PRICELIST_PAST_CURRENT_FUTURE = "sample-price-pricelist-past-current-future.xml";

	private static final String FILENAME_PRICES_STORE = "sample-price-store.xml";

	private static final String FILENAME_PRICES_EMPTY = "empty-price.xml";

	private static final String SITE_NO_ORGANISATION = "Z205";

	private static final String NODE_ID_ORGANISATION = "1000";

	private static final String SITE_NO_PRICELIST = "Z200";

	private static final String NODE_ID_PRICELIST = "05";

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

	private void mockReferenceData() throws Exception {
		mockOrganisationReferenceData();
		mockPriceListReferenceData();
	}

	private void mockOrganisationReferenceData() throws Exception {
		mockM031(SITE_NO_ORGANISATION, NODE_ID_ORGANISATION);
		mockM032(NODE_ID_ORGANISATION, true);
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

	@After
	public void teardown() {
		priceRepository.delete(articleNo);
	}

	@Test
	public void shouldSavePrice_PriceList() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForPriceListPrice();
	}

	@Test
	public void shouldSavePrice_PriceListOrganisation() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_ORGANISATION, organisationPriceMessageList);
		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0020Topic, organisationPriceMessageList);
		assertResponseForFullPriceWithPriceListAndOrganisation();
	}

	@Test
	public void shouldSavePrice_PriceList_PastAndFuture() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST_MULTIPLE_UOM, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST_FUTURE_RECORDS, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSiteAndPastAndFutureRecords();
	}

	@Test
	public void shouldNotSavePrice_OutOfSequence() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST_OLD, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForOutofSequenceMessage();
	}

	@Test
	public void shouldNotSavePrice_Duplicate() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForDuplicateMessage();
	}

	@Test
	public void shouldSavePrices_PriceListOldOrganisation() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_ORGANISATION_OLD, organisationPriceMessageList);
		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0020Topic, organisationPriceMessageList);
		assertResponseForOutofSequenceMessageWithDifferentSiteType();
	}

	@Test
	public void shouldSavePrices_PriceListTpr() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST_TPR, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSiteAndTpr();
	}

	@Test
	public void shouldSavePrices_PriceList_UpdatingExistingPrice() throws Exception {
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST_PAST_CURRENT_FUTURE, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecords();
	}

	@Test
	public void shouldSavePrice_Store() throws Exception {
		addMessageFromFile(FILENAME_PRICES_STORE, storePricemessageList);
		processMessage(i0165Topic, storePricemessageList);
		assertResponseForStorePrice();
	}

	@Test
	public void shouldSavePrice_PriceListStore() throws Exception {
		addMessageFromFile(FILENAME_PRICES_STORE, storePricemessageList);
		addMessageFromFile(FILENAME_PRICES_PRICELIST, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0165Topic, storePricemessageList);
		assertResponseForStorePriceAndPriceListMessage();
	}

	@Test
	public void shouldSavePrice_Organisation() throws Exception {
		addMessageFromFile(FILENAME_PRICES_ORGANISATION, organisationPriceMessageList);
		processMessage(i0020Topic, organisationPriceMessageList);
		assertResponseForOrganisationMessage();
	}

	@Test
	public void shouldSavePrice_Empty() throws Exception {
		addMessageFromFile(FILENAME_PRICES_EMPTY, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForEmptyPrice();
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

	private void assertResponseForFullPriceWithPriceListAndOrganisation() {
		final Price expectedPrice = PriceFactory.getPriceListAndOrganisationPrice();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForPriceListPrice() {
		final Price expectedPrice = PriceFactory.getPriceListPrice();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFullPriceWithMainChainSiteAndPastAndFutureRecords() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainHierarchyTypeAndPastAndFutureDates();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFullPriceWithMainChainSiteAndTpr() {
		final Price expectedPrice = PriceFactory.getPriceListPriceWithTpr();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecords() {
		final Price expectedPrice = PriceFactory.getPriceListPriceWithCurrentAndFutureDatedRecords();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForOutofSequenceMessage() {
		assertResponseForPriceListPrice();
	}

	private void assertResponseForDuplicateMessage() {
		assertResponseForPriceListPrice();
	}

	private void assertResponseForOutofSequenceMessageWithDifferentSiteType() {
		final Price expectedPrice = PriceFactory.getPriceListAndOutOfSequenceOrganisationPrice();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForStorePrice() {
		final Price expectedPrice = PriceFactory.getStorePrice();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForStorePriceAndPriceListMessage() {
		final Price expectedPrice = PriceFactory.getStorePriceAndPriceList();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForOrganisationMessage() {
		final Price expectedPrice = PriceFactory.getOrganisationPrice();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForEmptyPrice() {
		final Price expected = PriceFactory.buildEmptyPrice();
		final Price actual = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expected, actual);
	}


	private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPrice, actualPrice);
		assertThat(diff.getChanges()).hasSize(0);
	}

	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

}

package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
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
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class PriceAcceptanceTest {

	@Autowired
	private Listener listener;

	@Autowired
	private PriceRepository priceRepository;

	@Autowired
	private M031Service m031Service;

	private static String articleNo = "000000060121084006";

	private final String priceFileWithMainChainSiteTypeMODI = "sample-price.xml";

	private final String priceFileWithMainChainSiteTypeDIRC = "sample-price-dirc.xml";

	private final String outOfSequencePriceFileMODI = "sample-price-out-of-sequence.xml";

	private final String outOfSequencePriceFileDIRC = "sample-price-out-of-sequence-dirc.xml";

	private final String priceFileWithMainChainSiteTypeAndMultipleUomMODI = "sample-price-mainchain.xml";

	private final String priceFileWithMainChainSiteTypeAndMultipleUomDIRC = "sample-price-mainchain-dirc.xml";

	private final String priceFileWithOutletTypeMODI = "sample-price-with-outlet-sitetype.xml";

	private final String priceFileWithOutletTypeDIRC = "sample-price-with-outlet-sitetype-dirc.xml";

	private final String priceFileWithMainChainSiteTypeTypeAndMultiplePricesMODI = "sample-price-with-mainchain-site-future-records.xml";

	private final String priceFileWithMainChainSiteTypeTypeAndMultiplePricesDIRC = "sample-price-with-mainchain-site-future-records-dirc.xml";

	private final String priceFileWithMainChainSiteTypeAndTPRMODI = "sample-price-mainchain-TPR.xml";

	private final String priceFileWithMainChainSiteTypeAndTPRDIRC = "sample-price-mainchain-TPR-dirc.xml";

	private final String outofSequencePriceFileWithDifferentSiteTypeMODI = "out-of-sequence-sample-price-with-outlet-sitetype.xml";

	private final String outofSequencePriceFileWithDifferentSiteTypeDIRC = "out-of-sequence-sample-price-with-outlet-sitetype-dirc.xml";

	private final String pastCurrentAndFutureDatedMessageMODI = "past-current-and-future-dated-message.xml";

	private final String pastCurrentAndFutureDatedMessageDIRC = "past-current-and-future-dated-message-dirc.xml";

	private final String storePriceMessageMODI = "store-price.xml";

	private final String storePriceMessageDIRC = "store-price.xml";

	private final String emptyPriceMessage = "empty-price.xml";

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

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	// Use this when testing in embedded mongo to put values into the lookup collection
	@Before
	public void setUpBeforeTest() {
		m031Service.saveFromLoadedJson();
	}

	@After
	public void teardown() {
		priceRepository.delete(articleNo);
	}

	@Test
	public void testMessagesWithMainchainSiteType() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteTypeMODI, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSite();
	}

	@Test
	public void testMessagesWithMainchainAndOutletSiteType() throws Exception {
		validateMessagesWithMainchainAndOutletSiteType(priceFileWithMainChainSiteTypeMODI, priceFileWithOutletTypeMODI);
		validateMessagesWithMainchainAndOutletSiteType(priceFileWithMainChainSiteTypeDIRC, priceFileWithOutletTypeDIRC);
	}

	@Test
	public void testMessagesWithMainchainSiteTypeForPastAndFutureRecords() throws Exception {
		validateMessagesWithMainchainSiteTypeForPastAndFutureRecords(priceFileWithMainChainSiteTypeAndMultipleUomMODI, priceFileWithMainChainSiteTypeTypeAndMultiplePricesMODI);
		validateMessagesWithMainchainSiteTypeForPastAndFutureRecords(priceFileWithMainChainSiteTypeAndMultipleUomDIRC, priceFileWithMainChainSiteTypeTypeAndMultiplePricesDIRC);
	}

	@Test
	public void shouldNotSaveOutofSequencePriceMessage() throws Exception {
		validateShouldNotSaveOutofSequencePriceMessage(priceFileWithMainChainSiteTypeMODI, outOfSequencePriceFileMODI);
		validateShouldNotSaveOutofSequencePriceMessage(priceFileWithMainChainSiteTypeDIRC, outOfSequencePriceFileDIRC);
	}

	@Test
	public void shouldNotSaveDuplicatePriceMessage() throws Exception {
		validateShouldNotSaveDuplicatePriceMessage(priceFileWithMainChainSiteTypeMODI);
		validateShouldNotSaveDuplicatePriceMessage(priceFileWithMainChainSiteTypeDIRC);
	}

	@Test
	public void shouldSaveOutofSequencePriceMessageHavingDifferentHierarchyType() throws Exception {
		validateShouldSaveOutofSequencePriceMessageHavingDifferentHierarchyType(priceFileWithMainChainSiteTypeMODI, outofSequencePriceFileWithDifferentSiteTypeMODI);
	}

	@Test
	public void testMessagesWithMainchainSiteTypeAndTpr() throws Exception {
		validateTestMessagesWithMainchainSiteTypeAndTpr(priceFileWithMainChainSiteTypeAndTPRMODI);
		validateTestMessagesWithMainchainSiteTypeAndTpr(priceFileWithMainChainSiteTypeAndTPRDIRC);
	}

	@Test
	public void shouldFilterPastDatedRecordsAndSaveCurrentAndFutureRecord() throws Exception {
		validateShouldFilterPastDatedRecordsAndSaveCurrentAndFutureRecord(priceFileWithMainChainSiteTypeMODI, pastCurrentAndFutureDatedMessageMODI);
		validateShouldFilterPastDatedRecordsAndSaveCurrentAndFutureRecord(priceFileWithMainChainSiteTypeDIRC, pastCurrentAndFutureDatedMessageDIRC);
	}

	@Test
	public void shouldSaveStorePriceMessage() throws Exception {
		validateShouldSaveStorePriceMessage(storePriceMessageMODI);
		validateShouldSaveStorePriceMessage(storePriceMessageDIRC);
	}

	@Test
	public void shouldSaveStorePriceMessageAndPriceListMessage() throws Exception {
		validateShouldSaveStorePriceMessageAndPriceListMessage(storePriceMessageMODI, priceFileWithMainChainSiteTypeMODI);
		validateShouldSaveStorePriceMessageAndPriceListMessage(storePriceMessageDIRC, priceFileWithMainChainSiteTypeDIRC);
	}

	private void validateMessagesWithMainchainAndOutletSiteType(final String priceFileWithMainChainSiteType, final String priceFileWithOutletType) throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(priceFileWithOutletType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainAndOutlet();
	}

	private void validateMessagesWithMainchainSiteTypeForPastAndFutureRecords(final String priceFileWithMainChainSiteTypeAndMultipleUom, final String priceFileWithMainChainSiteTypeTypeAndMultiplePrices) throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteTypeAndMultipleUom, priceListMessageList);
		addMessageFromFile(priceFileWithMainChainSiteTypeTypeAndMultiplePrices, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSiteAndPastAndFutureRecords();
	}

	private void validateShouldNotSaveOutofSequencePriceMessage(final String priceFileWithMainChainSiteType, final String outOfSequencePriceFile) throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(outOfSequencePriceFile, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForOutofSequenceMessage();
	}

	private void validateShouldNotSaveDuplicatePriceMessage(final String priceFileWithMainChainSiteType) throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForDuplicateMessage();
	}

	private void validateShouldSaveOutofSequencePriceMessageHavingDifferentHierarchyType(final String priceFileWithMainChainSiteType, final String outofSequencePriceFileWithDifferentSiteType) throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(outofSequencePriceFileWithDifferentSiteType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForOutofSequenceMessageWithDifferentSiteType();
	}

	private void validateTestMessagesWithMainchainSiteTypeAndTpr(final String priceFileWithMainChainSiteTypeAndTrp) throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteTypeAndTrp, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSiteAndTpr();
	}

	private void validateShouldFilterPastDatedRecordsAndSaveCurrentAndFutureRecord(final String priceFileWithMainChainSiteType, final String pastCurrentAndFutureDatedMessage) throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(pastCurrentAndFutureDatedMessage, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecords();
	}

	private void validateShouldSaveStorePriceMessage(final String storePriceMessage) throws Exception {
		addMessageFromFile(storePriceMessage, storePricemessageList);
		processMessage(i0165Topic, storePricemessageList);
		assertResponseForStorePrice();
	}

	private void validateShouldSaveStorePriceMessageAndPriceListMessage(final String storePriceMessage, final String priceFileWithMainChainSiteType) throws Exception {
		addMessageFromFile(storePriceMessage, storePricemessageList);
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0165Topic, storePricemessageList);
		assertResponseForStorePriceAndPriceListMessage();
	}

	@Test
	public void shouldSaveEmptyPrice() throws Exception {
		addMessageFromFile(emptyPriceMessage, priceListMessageList);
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

	private void assertResponseForFullPriceWithMainChainAndOutlet() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainAndOutletSite();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFullPriceWithMainChainSite() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainSite();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFullPriceWithMainChainSiteAndPastAndFutureRecords() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainHierarchyTypeAndPastAndFutureDates();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFullPriceWithMainChainSiteAndTpr() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainSiteAndTpr();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecords() {
		final Price expectedPrice = PriceFactory.getPriceWithCurrentAndFutureDatedRecords();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForOutofSequenceMessage() {
		assertResponseForFullPriceWithMainChainSite();
	}

	private void assertResponseForDuplicateMessage() {
		assertResponseForFullPriceWithMainChainSite();
	}

	private void assertResponseForOutofSequenceMessageWithDifferentSiteType() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainAndOutOfSequenceOutletSite();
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

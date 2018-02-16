package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.extractor.domain.persistence.Price;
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

	private static String articleNoDIRC = "000000000022335090";

	private final String priceFileWithMainChainSiteType = "sample-price.xml";

	private final String priceFileWithMainChainAndMultipleCurrencies = "sample-price-mainchain-multiple-currencies.xml";

	private final String outOfSequencePriceFile = "sample-price-out-of-sequence.xml";

	private final String priceFileWithMainChainSiteTypeAndMultipleUom = "sample-price-mainchain.xml";

	private final String priceFileWithOutletType = "sample-price-with-outlet-sitetype.xml";

	private final String priceFileWithMainChainSiteTypeTypeAndMultiplePrices = "sample-price-with-mainchain-site-future-records.xml";

	private final String priceFileWithMainChainSiteTypeAndTPR = "sample-price-mainchain-TPR.xml";

	private final String outofSequencePriceFileWithDifferentSiteType = "out-of-sequence-sample-price-with-outlet-sitetype.xml";

	private final String pastCurrentAndFutureDatedMessage = "past-current-and-future-dated-message.xml";

	private final String storePriceMessage = "store-price.xml";

	private final String storePriceMessageWithMultipleCurrencies = "store-price-multiple-currencies.xml";

	private final String priceFileWithDircMessage = "sample-price-dirc.xml";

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
		priceRepository.delete(articleNoDIRC);
	}

	@Test
	public void testMessagesWithMainchainSiteType() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSite();
	}

	@Test
	public void testMessagesWithMainchainAndMultipleCurrencies() throws Exception {
		addMessageFromFile(priceFileWithMainChainAndMultipleCurrencies, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainAndMultipleCurrencies();
	}


	@Test
	public void testMessagesWithMainchainAndOutletSiteType() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(priceFileWithOutletType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainAndOutlet();
	}

	@Test
	public void testMessagesWithMainchainSiteTypeForPastAndFutureRecords() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteTypeAndMultipleUom, priceListMessageList);
		addMessageFromFile(priceFileWithMainChainSiteTypeTypeAndMultiplePrices, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSiteAndPastAndFutureRecords();
	}

	@Test
	public void shouldNotSaveOutofSequencePriceMessage() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(outOfSequencePriceFile, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForOutofSequenceMessage();
	}

	@Test
	public void shouldNotSaveDuplicatePriceMessage() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForDuplicateMessage();
	}

	@Test
	public void shouldSaveOutofSequencePriceMessageHavingDifferentHierarchyType() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(outofSequencePriceFileWithDifferentSiteType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForOutofSequenceMessageWithDifferentSiteType();
	}

	@Test
	public void testMessagesWithMainchainSiteTypeAndTpr() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteTypeAndTPR, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFullPriceWithMainChainSiteAndTpr();
	}

	@Test
	public void shouldFilterPastDatedRecordsAndSaveCurrentAndFutureRecord() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(pastCurrentAndFutureDatedMessage, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecords();
	}

	@Test
	public void shouldSaveStorePriceMessage() throws Exception {
		addMessageFromFile(storePriceMessage, storePricemessageList);
		processMessage(i0165Topic, storePricemessageList);
		assertResponseForStorePrice();
	}

	@Test
	public void shouldSaveDircMessage() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		addMessageFromFile(priceFileWithDircMessage, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		assertResponseForDirc();
	}

	@Test
	public void shouldSaveStorePriceMessageWithMultipleCurrencies() throws Exception {
		addMessageFromFile(storePriceMessageWithMultipleCurrencies, storePricemessageList);
		processMessage(i0165Topic, storePricemessageList);
		assertResponseForStorePriceWithMultipleCurrencies();
	}

	@Test
	public void shouldSaveStorePriceMessageAndPriceListMessage() throws Exception {
		addMessageFromFile(storePriceMessage, storePricemessageList);
		addMessageFromFile(priceFileWithMainChainSiteType, priceListMessageList);
		processMessage(i0020Topic, priceListMessageList);
		processMessage(i0165Topic, storePricemessageList);
		assertResponseForStorePriceAndPriceListMessage();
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

	private void assertResponseForFullPriceWithMainChainAndMultipleCurrencies() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainAndMultipleCurrencies();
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

	private void assertResponseForStorePriceWithMultipleCurrencies() {
		final Price expectedPrice = PriceFactory.getStorePriceWithMultipleCurrencies();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}


	private void assertResponseForStorePriceAndPriceListMessage() {
		final Price expectedPrice = PriceFactory.getStorePriceAndPriceList();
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

	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

}

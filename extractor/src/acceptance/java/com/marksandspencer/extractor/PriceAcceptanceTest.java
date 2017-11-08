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

	private final String priceFileWithMainChainSiteType = "sample-price.xml";

	private final String outOfSequencePriceFile = "sample-price-out-of-sequence.xml";

	private final String priceFileWithMainChainSiteTypeAndMultipleUom = "sample-price-mainchain.xml";

	private final String priceFileWithOutletType = "sample-price-with-outlet-sitetype.xml";

	private final String priceFileWithMainChainSiteTypeTypeAndMultiplePrices = "sample-price-with-mainchain-site-future-records.xml";

	private final String duplicatePriceFileWithMainChainSiteType = "sample-price.xml";

	private final String priceFileWithMainChainSiteTypeAndTPR = "sample-price-mainchain-TPR.xml";

	private final String outofSequencePriceFileWithDifferentSiteType = "out-of-sequence-sample-price-with-outlet-sitetype.xml";

	private final String pastCurrentAndFutureDatedMessage = "past-current-and-future-dated-message.xml";

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);


	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	private static KafkaTemplate<Price, String> template;

	final List<String> priceMessage = new ArrayList<>();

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
		addMessageFromFile(priceFileWithMainChainSiteType);
		processMessage();
		assertResponseForFullPriceWithMainChainSite();
	}

	@Test
	public void testMessagesWithMainchainAndOutletSiteType() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType);
		addMessageFromFile(priceFileWithOutletType);
		processMessage();
		assertResponseForFullPriceWithMainChainAndOutlet();
	}

	@Test
	public void testMessagesWithMainchainSiteTypeForPastAndFutureRecords() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteTypeAndMultipleUom);
		addMessageFromFile(priceFileWithMainChainSiteTypeTypeAndMultiplePrices);
		processMessage();
		assertResponseForFullPriceWithMainChainSiteAndPastAndFutureRecords();
	}

	@Test
	public void shouldNotSaveOutofSequencePriceMessage() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType);
		addMessageFromFile(outOfSequencePriceFile);
		processMessage();
		assertResponseForOutofSequenceMessage();
	}

	@Test
	public void shouldNotSaveDuplicatePriceMessage() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType);
		addMessageFromFile(duplicatePriceFileWithMainChainSiteType);
		processMessage();
		assertResponseForDuplicateMessage();
	}

	@Test
	public void shouldSaveOutofSequencePriceMessageHavingDifferentHierarchyType() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType);
		addMessageFromFile(outofSequencePriceFileWithDifferentSiteType);
		processMessage();
		assertResponseForOutofSequenceMessageWithDifferentSiteType();
	}

	@Test
	public void testMessagesWithMainchainSiteTypeAndTpr() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteTypeAndTPR);
		processMessage();
		assertResponseForFullPriceWithMainChainSiteAndTpr();
	}

	@Test
	public void shouldFilterPastDatedRecordsAndSaveCurrentAndFutureRecord() throws Exception {
		addMessageFromFile(priceFileWithMainChainSiteType);
		addMessageFromFile(pastCurrentAndFutureDatedMessage);
		processMessage();
		assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecords();
	}


	private void addMessageFromFile(final String message) throws Exception {
		final String messageFromFile = FileUtils.readFile(message);
		priceMessage.add(messageFromFile);
	}

	private void processMessage() throws Exception {
		for (String messageFromFile:priceMessage) {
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



	private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPrice, actualPrice);
		assertThat(diff.getChanges()).hasSize(0);
	}

	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

}

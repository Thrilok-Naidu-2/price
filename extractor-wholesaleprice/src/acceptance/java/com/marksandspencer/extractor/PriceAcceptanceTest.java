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
import org.junit.Ignore;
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

	private final String wholesalePriceMessage = "sample-wholesale-price.xml";

	private final String wholesalePriceWithMultipleCurrenciesMessage = "sample-wholesale-price-with-multiple-currencies.xml";

	private final String outOfSequenceWholesalePriceMessage = "sample-wholesalePrice-out-of-sequence.xml";

	private final String outOfSequenceWholesalePriceWithDifferentHierarchyMessage = "wholesale-price-out-of-sequence-with-different-hierarchy.xml";

	private final String wholesalePastCurrentAndFutureDatedMessage = "wholesale-past-current-and-future-dated-message.xml";

	private final String wholesaleFutureDatedMessage = "wholesale-future-dated-message.xml";

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	@Value("${kafka.i0036.topic}")
	private String i0036Topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	private static KafkaTemplate<Price, String> template;

	final List<String> wholesalePriceMessageList = new ArrayList<>();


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
	public void shouldSaveWholesalePriceMessage() throws Exception {
		addMessageFromFile(wholesalePriceMessage, wholesalePriceMessageList);
		processMessage(i0036Topic, wholesalePriceMessageList);
		assertResponseForWholesalePrice();
	}

	@Test
	public void shouldSaveWholesalePriceWithMultipleCurrenciesMessage() throws Exception {
		addMessageFromFile(wholesalePriceWithMultipleCurrenciesMessage, wholesalePriceMessageList);
		processMessage(i0036Topic, wholesalePriceMessageList);
		assertResponseForWholesalePriceWithMultipleCurrencies();
	}

	@Test
	public void shouldNotSaveOutofSequenceWholesalePriceMessage() throws Exception {
		addMessageFromFile(wholesalePriceMessage, wholesalePriceMessageList);
		addMessageFromFile(outOfSequenceWholesalePriceMessage, wholesalePriceMessageList);
		processMessage(i0036Topic, wholesalePriceMessageList);
		assertResponseForOutofSequenceWholesalePriceMessage();
	}

	@Test
	public void shouldNotSaveDuplicateWholesalePriceMessage() throws Exception {
		addMessageFromFile(wholesalePriceMessage, wholesalePriceMessageList);
		addMessageFromFile(wholesalePriceMessage, wholesalePriceMessageList);
		processMessage(i0036Topic, wholesalePriceMessageList);
		assertResponseForDuplicateWholesalePriceMessage();
	}

	@Test
	@Ignore
	public void testMessagesWithWholesalePriceForCurrentAndFutureRecords() throws Exception {
		addMessageFromFile(wholesalePriceMessage, wholesalePriceMessageList);
		addMessageFromFile(wholesaleFutureDatedMessage, wholesalePriceMessageList);
		processMessage(i0036Topic, wholesalePriceMessageList);
		assertResponseForWholesalePriceWithCurrentAndFutureRecords();
	}

	@Test
	public void shouldSaveOutofSequenceWholesalePriceMessageHavingDifferentHierarchy() throws Exception {
		addMessageFromFile(wholesalePriceMessage, wholesalePriceMessageList);
		addMessageFromFile(outOfSequenceWholesalePriceWithDifferentHierarchyMessage, wholesalePriceMessageList);
		processMessage(i0036Topic, wholesalePriceMessageList);
		assertResponseForOutofSequenceWholeSalePriceMessageWithDifferentHierarchy();
	}

	@Test
	public void shouldFilterPastDatedRecordsAndSaveCurrentAndFutureRecordForWholeSalePrice() throws Exception {
		addMessageFromFile(wholesalePriceMessage, wholesalePriceMessageList);
		addMessageFromFile(wholesalePastCurrentAndFutureDatedMessage, wholesalePriceMessageList);
		processMessage(i0036Topic, wholesalePriceMessageList);
		assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecordsForWholesale();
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

	private void assertResponseForWholesalePrice() {
		final Price expectedPrice = PriceFactory.getWholesalePrice();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForWholesalePriceWithMultipleCurrencies() {
		final Price expectedPrice = PriceFactory.getWholesalePriceWithMultipleCurrencies();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForDuplicateWholesalePriceMessage() {
		assertResponseForWholesalePrice();
	}

	private void assertResponseForOutofSequenceWholeSalePriceMessageWithDifferentHierarchy() {
		final Price expectedPrice = PriceFactory.getWholeSaePriceOutofSequenceWithDifferentHierarchy();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForWholesalePriceWithCurrentAndFutureRecords() {
		final Price expectedPrice = PriceFactory.getWholesalePriceWithCurrentAndFutureDates();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForOutofSequenceWholesalePriceMessage() {
		assertResponseForWholesalePrice();
	}

	private void assertResponseForFilteredPastRecordsAndSavedCurrentAndFutureRecordsForWholesale() {
		final Price expectedPrice = PriceFactory.getWholesalePriceWithPastCurrentAndFutureDatedRecords();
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

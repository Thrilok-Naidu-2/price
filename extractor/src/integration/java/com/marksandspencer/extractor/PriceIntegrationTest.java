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
import org.junit.Ignore;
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
public class PriceIntegrationTest {
	@Autowired
	private Listener listener;

	@Autowired
	private PriceRepository priceRepository;

    @Autowired
    private M031Service m031Service;

	private static String articleNo = "000000060121084006";

    private static String articleNoDIRC = "000000000022335090";

    private final String priceFileWithMainChainSiteType = "sample-price.xml";

	private final String storePriceMessage = "store-price.xml";

	private final String priceFileWithDIRC = "sample-price-DIRC.xml";

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	@Value("${kafka.i0020.topic}")
	private String i0020Topic;

	@Value("${kafka.i0165.topic}")
	private String i0165Topic;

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
		addMessageFromFile(priceFileWithMainChainSiteType);
		processMessage(i0020Topic);
		assertResponseForFullPriceWithMainChainSite();
	}

	@Test
	public void shouldSaveStorePriceMessage() throws Exception {
		addMessageFromFile(storePriceMessage);
		processMessage(i0165Topic);
		assertResponseForStorePrice();
	}

	@Test
	public void shouldSaveMessageWithDIRC() throws Exception {
	    addMessageFromFile(priceFileWithDIRC);
	    processMessage(i0020Topic);
	    assertResponseForDIRC();
    }

    private void addMessageFromFile(final String message) throws Exception {
		final String messageFromFile = FileUtils.readFile(message);
		priceMessage.add(messageFromFile);
	}

	private void processMessage(String topic) throws Exception {
		for (String messageFromFile:priceMessage) {
			putMessageOnKafka(topic, messageFromFile);
			listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
			listener.resetLatch();
			Thread.sleep(5000);
		}
	}

	private void assertResponseForFullPriceWithMainChainSite() {
		final Price expectedPrice = PriceFactory.getPriceWithMainChainSite();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

	private void assertResponseForStorePrice() {
		final Price expectedPrice = PriceFactory.getStorePrice();
		final Price actualPrice = findByArticleNo(articleNo);
		assertObjectsHaveSameData(expectedPrice, actualPrice);
	}

    private void assertResponseForDIRC() {
        final Price expectedPrice = PriceFactory.getPriceWithDIRC();
        final Price actuPrice = findByArticleNo(articleNoDIRC);
        assertObjectsHaveSameData(expectedPrice, actuPrice);
    }

    private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPrice, actualPrice);
		assertThat(diff.getChanges()).hasSize(0);
	}

	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

	private void putMessageOnKafka(final String topic, final String message) throws Exception {
		Thread.sleep(2000);
		template.send(topic, message);
	}
}

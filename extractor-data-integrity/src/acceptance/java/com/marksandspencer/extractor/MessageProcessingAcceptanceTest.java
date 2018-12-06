package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.enums.InterfaceType;

import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.utils.files.FileUtils;


import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
/*
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
*/
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.junit4.SpringRunner;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


/*@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})*/

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class MessageProcessingAcceptanceTest {

	private static final String FILE_NAME_PRICE = "sample-I0020.xml";

	public static final String FILE_NAME_PRICE_MD_INTERFACE_MISSING = "sample-I0020-mdinterface-missing.xml";

	public static final String FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0020-daterange-exceeds-maximum.xml";

	public static final String FILE_NAME_PRICE_INVALID_FRANCHISE_NAME = "sample-I0020-invalid-franchise.xml";

	private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener priceExtractor;

	@Autowired
	private DataIntegrityRepository dataIntegrityRepository;


	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	//@Autowired
	//private KafkaEmbedded embeddedKafka;

	private static KafkaTemplate<DataIntegrityResult, String> template;

	private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
/*
    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeEach
    public void setUp() throws Exception {
        this.template = buildKafkaTemplate();
        this.template.setDefaultTopic(topic);

    }*/

    //@BeforeEach
	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

    @After
	public void tearDown() {
		final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
		for (String id : ids) {
			dataIntegrityRepository.deleteById(id);
		}
	}

	@Test
	public void shouldAddOneDataIntegrityResultsForPriceFromKafkaMessage() throws InterruptedException {
		System.out.println(".......................test....1");
		addMessageToKafkaFromFile(FILE_NAME_PRICE);
		System.out.println(".......................test....2");
		getDataIntegrityResultsList();
		System.out.println(".......................test....3");
		assertNumberOfRepositoryEntries(1);
		System.out.println(".......................test....4");
		assertPriceData();
		System.out.println(".......................test....5");
	}


	@Test
	public void shouldNotAddDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_LOCATION);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
		assertLocationData();
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRICE_MD_INTERFACE_MISSING);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
	}


	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithInvalidFranchiseNameFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRICE_INVALID_FRANCHISE_NAME);
		getDataIntegrityResultsList();
		assertNumberOfRepositoryEntries(0);
	}

	private void getDataIntegrityResultsList() {
		dataIntegrityResults = dataIntegrityRepository.findAll();
	}


	private void assertPriceData() {
		assertEquals(InterfaceType.I0020, dataIntegrityResults.get(0).getInterfaceType());
		assertEquals("WBBDLD05_0000001261206889", dataIntegrityResults.get(0).getSourceTransactionId());
		assertEquals(2, dataIntegrityResults.get(0).getAdditionalIDocsInSap().size());
		assertEquals(2, dataIntegrityResults.get(0).getiDocNumberPerSiteInSap().size());
		assertEquals(1, dataIntegrityResults.get(0).getiDocCountPerUomPerSiteInSap().values().size());
	}


	private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
		assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
	}

	private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
		System.out.println(".......................addMessageToKafkaFromFile....1");
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}


	private void putMessageOnKafka(final String message) throws InterruptedException {
		System.out.println(".......................putMessageOnKafka....1");
		priceExtractor.resetLatch();
		template.send(topic, message);
		System.out.println(".......................putMessageOnKafka....2");
		priceExtractor.getLatch().await();



		System.out.println(".......................putMessageOnKafka....3");
	}


	private Set<String> getUniqueSourceTransactionIdsFromMessages() {
		final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
		return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
	}

	private void assertLocationData() {
		assertEquals(0, dataIntegrityResults.size());
	}

}

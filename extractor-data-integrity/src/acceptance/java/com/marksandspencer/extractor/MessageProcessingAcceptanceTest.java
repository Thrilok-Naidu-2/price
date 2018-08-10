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
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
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

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class MessageProcessingAcceptanceTest {

	private static final String FILE_NAME_PRODUCT = "sample-I0016.xml";

	private static final String FILE_NAME_LOCATION = "sample-I0006.xml";

	public static final String FILE_NAME_PRODUCT_MD_INTERFACE_MISSING = "sample-I0016-mdinterface-missing.xml";

	public static final String FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0016-daterange-exceeds-maximum.xml";

	public static final String FILE_NAME_PRODUCT_INVALID_FRANCHISE_NAME = "sample-I0020-invalid-franchise.xml";

	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener productExtractor;

	@Autowired
	private DataIntegrityRepository dataIntegrityRepository;


	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	private static KafkaTemplate<DataIntegrityResult, String> template;

	private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@After
	public void tearDown() {
		final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();

		for (String id : ids) {
			dataIntegrityRepository.delete(id);
		}
	}

	@Test
	public void shouldAddOneDataIntegrityResultsForProductFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(1);

		assertProductData();
	}


	@Test
	public void shouldAddTwoDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_LOCATION);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(2);

		assertLocationData();
	}


	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT_MD_INTERFACE_MISSING);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(0);
	}


	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(0);
	}

	@Test
	public void shouldNotAddDataIntegrityResultsForMessageWithInvalidFranchiseNameFromKafkaMessage() throws InterruptedException {
		addMessageToKafkaFromFile(FILE_NAME_PRODUCT_INVALID_FRANCHISE_NAME);

		getDataIntegrityResultsList();

		assertNumberOfRepositoryEntries(0);
	}

	private void getDataIntegrityResultsList() {
		dataIntegrityResults = dataIntegrityRepository.findAll();
	}

	private void assertProductData() {
		assertEquals(0L, dataIntegrityResults.get(0).getiDocCountInMongo());
		assertEquals(InterfaceType.I0016, dataIntegrityResults.get(0).getInterfaceType());
		assertEquals(9371L, dataIntegrityResults.get(0).getiDocCountInSap());
	}

	private void assertLocationData() {
		assertEquals(InterfaceType.I0006, dataIntegrityResults.get(0).getInterfaceType());
		assertEquals(InterfaceType.I0006, dataIntegrityResults.get(1).getInterfaceType());
		assertEquals("CLFMAS01_0000001261199686", dataIntegrityResults.get(0).getSourceTransactionId());
		assertEquals("CLSMAS03_0000001261199686", dataIntegrityResults.get(1).getSourceTransactionId());
		assertEquals(null, dataIntegrityResults.get(0).getAdditionalIDocsInSap());
		assertEquals(null, dataIntegrityResults.get(1).getAdditionalIDocsInSap());
	}


	private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
		assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
	}

	private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}


	private void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		productExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		productExtractor.resetLatch();
	}


	private Set<String> getUniqueSourceTransactionIdsFromMessages() {
		final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
		return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
	}

}

package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.PriceExtractor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.helper.FileUtils;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

	private final String priceFileName = "sample-price.xml";

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	private final I0020Message i0020Message = (I0020Message) FileUtils.convertXmlFileToObject(priceFileName, I0020Message.class);

	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	private static KafkaTemplate<Price, String> template;

	private final String locationMessage = FileUtils.readFile(priceFileName);

	private static String articleNo;

	@Autowired
	private PriceExtractor priceExtractor;

	@Before
	public void before() {
		articleNo = retrieveArticleNo();
	}

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@After
	public void teardown() {
		priceRepository.delete(articleNo);
	}

	@Test
	public void addKafkaMessageSuccess() throws Exception {
		putMessageOnKafka(topic, locationMessage);
		listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		//Thread.sleep(400);
		assertResponseForFullPrice();
	}

	private void assertResponseForFullPrice() {
		assertThat(findByArticleNo(articleNo)).isNotNull();
		Assert.assertEquals(findByArticleNo(articleNo).getProductId(), articleNo);
		final Price expectedPrice = createPrice();
		final Price actualPrice = findByArticleNo(articleNo);
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPrice, actualPrice);
		assertThat(diff.getChanges()).hasSize(0);

	}
	private Price findByArticleNo(final String productId) {
		return priceRepository.findByProductId(productId);
	}

	private void putMessageOnKafka(final String topic, final String message) throws Exception {
	//	Thread.sleep(2000);
		template.send(topic, message);
	}


	private String retrieveArticleNo() {
		final String articleNo = i0020Message.getPayload().getAssortmentList().get(0).getArticleNo();
		return articleNo;
	}

	private Price createPrice() {
		final Price expectedPrice = new Price();
		expectedPrice.setProductId("000000060121084006");
		expectedPrice.setCreatedTimeStamp(LocalDateTime.parse("2017-05-12T06:01:13"));
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType("MAINCHAIN");
		priceHierarchy.setPriceInfoList(getPriceInfos());
		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);
		expectedPrice.setPriceHierarchies(priceHierarchyList);
		return expectedPrice;
	}

	private List<PriceInfo> getPriceInfos() {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setPriceTypeIndicator("F");
		priceInfo.setAmount(new BigDecimal("30.00"));
		priceInfo.setValidFrom(LocalDate.parse("2017-05-12"));
		priceInfo.setValidTo(LocalDate.parse("9999-12-31"));
		priceInfo.setCurrency("GBP");

		final List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(priceInfo);
		return priceInfos;
	}

}

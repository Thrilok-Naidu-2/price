package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.persistence.Price;

import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;

import com.marksandspencer.utils.files.FileUtils;
import org.json.simple.parser.ParseException;
//import org.junit.After;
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


//import java.time.Instant;
//import java.util.List;
import java.time.Instant;
import java.util.Map;
//import java.util.Set;
import java.util.concurrent.TimeUnit;
//import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
public class MessageProcessingAcceptanceTest {

    private static final String FILE_PRICE_UPDATE_EVENT = "sample-price-update-event.json";

    private static final String PRODUCT_ID = "000000000000000001";

    private static final String EVENTIME = "2018-09-05T08:42:21Z";

    private Price price = new Price();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private Listener updateEventExtractor;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<String, String> template;


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);

    }


    @After
    public void tearDown() {
        priceRepository.delete(PRODUCT_ID);
    }


    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        updateEventExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        updateEventExtractor.resetLatch();
    }

    @Test
    public void shouldUpdateAdminFromKafkaMessage() throws InterruptedException, ParseException {
        createtestPricedatawithAdmin();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
        assertPriceUpdateData();

    }

    @Test
    public void shouldCreatedAdminFromKafkaMessage() throws InterruptedException, ParseException {
        createtestPricedatawithoutAdmin();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet();
        assertPriceUpdateData();

    }

    private  void createtestPricedatawithAdmin() {
        Price testPrice = PriceFactory.createPriceWithAdmin(PRODUCT_ID);
        priceRepository.save(testPrice);

    }

    private void createtestPricedatawithoutAdmin() {
        Price testPrice = PriceFactory.createPriceWithoutAdmin(PRODUCT_ID);
        priceRepository.save(testPrice);
    }


    private void getUpdateEventResultSet() {
        price  = priceRepository.findByProductId(PRODUCT_ID);
    }

    private void assertPriceUpdateData() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID);
        assertEquals(price.getAdminPrice().getLabelType(), "N");
        assertEquals(price.getAdminPrice().getLastUpdatedTimeStamp(), Instant.parse(EVENTIME));
    }

}

package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.CacheFactory;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.repository.BuomValuesCacheRepository;
import org.json.simple.parser.ParseException;
import org.junit.ClassRule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@DisplayName("Update Average Price Acceptance Test")
public class UpdateAveragePriceAcceptanceTest {

    private static final String FILE_PRICE_UPDATE_EVENT = "sample-price-update-event.json";

    private static final String FILE_PRICE_ORGANIZATION_UPDATE_EVENT = "sample-price-update-event-organization.json";

    private static final String FILE_PRICE_UPDATE_EVENT_LW_KGM = "sample-price-update-event_lw.json";

    private static final String FILE_PRICE_UPDATE_EVENT_LW_EA = "sample-price-update-event_lw_ea.json";

    private static final String FILE_PRICE_UPDATE_EVENT_LW_LTR = "sample-price-update-event_lw_ltr.json";

    private static final String PRODUCT_ID = "000000000000000001";

    private static final String I0016_IDOC_NUMBER = "0000001972125820";

    private static final String PRODUCT_ID1 = "000000000000000002";

    private static final String PRODUCT_ID2 = "000000000000000003";

    private static final String PRODUCT_ID3 = "000000000000000004";

    private static final String EVENT_TIME = "2018-09-05T08:42:21Z";

    private Price price = new Price();

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    protected PriceRepository priceRepository;

    @Autowired
    protected CacheLoader cacheLoader;

    @Autowired
    protected BuomValuesCacheRepository bumValuesCacheRepository;

    @Autowired
    private GenericListener updateEventExtractor;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<String, String> template;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @BeforeEach
    public void setUpBeforeTest() throws Exception {
        bumValuesCacheRepository.saveAll(CacheFactory.createBuomValuesCache());
        cacheLoader.refreshBumValuesCache();
    }

    @AfterEach
    public void tearDown() {
        priceRepository.deleteById(PRODUCT_ID);
        priceRepository.deleteById(PRODUCT_ID1);
        priceRepository.deleteById(PRODUCT_ID2);
        priceRepository.deleteById(PRODUCT_ID3);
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
    @DisplayName("Should Not Update Active Uom For Catch Weight For Non Store Level Prices")
    public void shouldNotUpdateActiveUomForCatchWeightForNonStoreLevelPrices() throws InterruptedException, ParseException {
        createTestPriceDataWithMultipleLevels();
        addMessageFromFile(FILE_PRICE_ORGANIZATION_UPDATE_EVENT);
        getUpdateEventResultSet(PRODUCT_ID3);
        assertPriceNotUpdatedCatchWeight();
    }

    @Test
    @DisplayName("Should Update Active Uom For Catch Weight")
    public void shouldUpdateActiveUomForCatchWeight() throws InterruptedException, ParseException {
        createTestPriceDataWithActiveUomEa();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        getUpdateEventResultSet(PRODUCT_ID);
        assertPriceUpdateDataCatchWeight();
    }

    @Test
    @DisplayName("Should Update Active Uom For Lose Weight Kgm")
    public void shouldUpdateActiveUomForLoseWeightKgm() throws InterruptedException, ParseException {
        createTestPriceDataWithActiveUomKgm();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT_LW_KGM);
        getUpdateEventResultSet(PRODUCT_ID);
        assertPriceUpdateDataLoseWeightKgm();
    }

    @Test
    @DisplayName("Should Update Active Uom For Lose Weight Ea")
    public void shouldUpdateActiveUomForLoseWeightEa() throws InterruptedException, ParseException {
        createTestPriceDataWithActiveUomKgm(PRODUCT_ID1);
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT_LW_EA);
        getUpdateEventResultSet(PRODUCT_ID1);
        assertPriceUpdateDataLoseWeightEa();
    }

    @Test
    @DisplayName("Should Update Active Uom For Lose Weight Ltr")
    public void shouldUpdateActiveUomForLoseWeightLtr() throws InterruptedException, ParseException {
        createTestPriceDataWithActiveUomKgm(PRODUCT_ID2);
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT_LW_LTR);
        getUpdateEventResultSet(PRODUCT_ID2);
        assertPriceUpdateDataLoseWeightLtr();
    }

    private void createTestPriceDataWithActiveUomEa() {
        Price testPrice = PriceFactory.buildPricedataEa(PRODUCT_ID);
        priceRepository.save(testPrice);
    }

    private void createTestPriceDataWithMultipleLevels() {
        Price testPrice = PriceFactory.buildPricedataWithMultipleLevel(PRODUCT_ID3);
        priceRepository.save(testPrice);
    }

    private void createTestPriceDataWithActiveUomKgm(String productId) {
        Price testPrice = PriceFactory.buildPricedataKgm(productId);
        priceRepository.save(testPrice);
    }

    private void createTestPriceDataWithActiveUomKgm() {
        Price testPrice = PriceFactory.buildPricedataKgm(PRODUCT_ID);
        priceRepository.save(testPrice);
    }

    private void getUpdateEventResultSet(String ProductId) {
        price = priceRepository.findByProductId(ProductId);
    }

    private void assertPriceUpdateDataCatchWeight() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID);
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), "23.00");
    }

    private void assertPriceNotUpdatedCatchWeight() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID3);
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(1).isActive(), true);
        assertNull(price.getPriceHierarchies().get(1).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount());
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), "23.00");
    }

    private void assertPriceUpdateDataLoseWeightKgm() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID);
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice(), PriceEnums.UnitOfPrice.KGM);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive(), true);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), null);
    }

    private void assertPriceUpdateDataLoseWeightLtr() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID2);
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice(), PriceEnums.UnitOfPrice.KGM);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(2).getUnitOfPrice(), PriceEnums.UnitOfPrice.LTR);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(2).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), null);
    }

    private void assertPriceUpdateDataLoseWeightEa() throws InterruptedException {
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), true);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice(), PriceEnums.UnitOfPrice.KGM);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), null);
    }
}

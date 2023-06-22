package com.marksandspencer.extractor;


import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.CacheFactory;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import com.marksandspencer.utils.datetime.InstantUtils;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.repository.BuomValuesCacheRepository;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
@Profile("acceptanceTest")
public class UpdateAveragePriceAcceptanceTest {

    private static final String FILE_PRICE_UPDATE_EVENT = "sample-price-update-event.json";

    private static final String FILE_PRICE_UPDATE_EVENT_LW_KGM = "sample-price-update-event_lw.json";

    private static final String FILE_PRICE_UPDATE_EVENT_LW_EA = "sample-price-update-event_lw_ea.json";

    private static final String FILE_PRICE_UPDATE_EVENT_LW_LTR = "sample-price-update-event_lw_ltr.json";

    private static final String PRODUCT_ID = "000000000000000001";

    private static final String I0016_IDOC_NUMBER = "0000001972125820";

    private static final String PRODUCT_ID1 = "000000000000000002";

    private static final String PRODUCT_ID2 = "000000000000000003";

    private static final String EVENT_TIME = "2018-09-05T08:42:21Z";

    private static final String MULTI_NODE = "MULTI";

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

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    private static final Instant CREATED_TIMESTAMP = InstantUtils.fromIsoDateTime("2021-07-01T07:01:13Z");


    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
    }

    @BeforeEach
    public void setUpBeforeTest() throws Exception {
        bumValuesCacheRepository.saveAll(CacheFactory.createBuomValuesCache());
        cacheLoader.refreshBuomValuesCache();
        Thread.sleep(5000);
    }


    @AfterEach
    public void tearDown() {
        priceRepository.deleteById(PRODUCT_ID);
        priceRepository.deleteById(PRODUCT_ID1);
        priceRepository.deleteById(PRODUCT_ID2);
    }

    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        updateEventExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);
        updateEventExtractor.resetLatch();
    }

    @Test
    public void shouldUpdateActiveUomForCatchWeight() throws InterruptedException, ParseException {
        createTestPriceDataWithActiveUomEa();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT);
        Thread.sleep(30000);
        getUpdateEventResultSet(PRODUCT_ID);
        assertPriceUpdateDataCatchWeight();
    }

    @Test
    public void shouldUpdateActiveUomForLoseWeightKgm() throws InterruptedException, ParseException {
        createTestPriceDataWithActiveUomKgm();
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT_LW_KGM);
        getUpdateEventResultSet(PRODUCT_ID);
        assertPriceUpdateDataLoseWeightKgm();
    }

    @Test
    public void shouldUpdateActiveUomForLoseWeightEa() throws InterruptedException, ParseException {
        createTestPriceDataWithActiveUomKgm(PRODUCT_ID1);
        addMessageFromFile(FILE_PRICE_UPDATE_EVENT_LW_EA);
        getUpdateEventResultSet(PRODUCT_ID1);
        assertPriceUpdateDataLoseWeightEa();
    }

    @Test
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

    private  void createTestPriceDataWithActiveUomKgm(String productId) {
        Price testPrice = PriceFactory.buildPricedataKgm(productId);
        priceRepository.save(testPrice);
    }

    private  void createTestPriceDataWithActiveUomKgm() {
        Price testPrice = PriceFactory.buildPricedataKgm(PRODUCT_ID);
        priceRepository.save(testPrice);
    }

    private void getUpdateEventResultSet(String ProductId) {
        price  = priceRepository.findByProductId(ProductId);
    }

    private void assertPriceUpdateDataCatchWeight() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID);
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getLastUpdatedNodeId(), MULTI_NODE);
        assertNotEquals(price.getCreatedTimeStamp(), CREATED_TIMESTAMP);
        assertEquals(price.getCreatedTimeStamp(), price.getPriceHierarchies().get(0).getLastUpdated());
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), "23.00");
    }


    private void assertPriceUpdateDataLoseWeightKgm() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID);
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getLastUpdatedNodeId(), MULTI_NODE);
        assertNotEquals(price.getCreatedTimeStamp(), CREATED_TIMESTAMP);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice(), PriceEnums.UnitOfPrice.KGM);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive(), true);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), null);
    }

    private void assertPriceUpdateDataLoseWeightLtr() throws InterruptedException {
        assertEquals(price.getProductId(), PRODUCT_ID2);
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertEquals(price.getLastUpdatedNodeId(), MULTI_NODE);
        assertNotEquals(price.getCreatedTimeStamp(), CREATED_TIMESTAMP);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice(), PriceEnums.UnitOfPrice.KGM);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(2).getUnitOfPrice(), PriceEnums.UnitOfPrice.LTR);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(2).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), null);
    }

    private void assertPriceUpdateDataLoseWeightEa() throws InterruptedException {
        assertEquals(price.getI0016IdocNumber(), I0016_IDOC_NUMBER);
        assertNotEquals(price.getCreatedTimeStamp(), CREATED_TIMESTAMP);
        assertEquals(price.getLastUpdatedNodeId(), MULTI_NODE);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getUnitOfPrice(), PriceEnums.UnitOfPrice.EA);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).isActive(), true);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice(), PriceEnums.UnitOfPrice.KGM);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive(), false);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(1).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), null);
    }
}

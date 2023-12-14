package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.exception.PriceExtractorException;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.CacheLoaderFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.I0165PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.domain.ProductCatchweightCache;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import com.marksandspencer.utils.middleware.repository.ProductCatchweightCacheRepository;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.metamodel.clazz.EntityDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
public abstract class AbstractPriceAcceptanceTest {

    @Autowired
    private Listener listener;

    @Autowired
    protected PriceRepository priceRepository;

    @Autowired
    protected FilteredPriceEventsRepository filteredPriceEventsRepository;

    @Autowired
    private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

    @Autowired
    private ProductCatchweightCacheRepository productCatchweightCacheRepository;

    @Autowired
    protected CacheLoader cacheLoader;

    @MockBean
    private M031Service m031Service;

    @MockBean
    private M032Service m032Service;

    @Value("${kafka.timeout:600000}")
    private int kafkaTimeout;

    @Value("#{'${spring.kafka.topic.i0020}'.split(',')}")
    protected List<String> i0020Topics;

    @Value("#{'${spring.kafka.topic.i2789}'.split(',')}")
    protected List<String> i2789Topics;

    @Value("#{'${spring.kafka.topic.i0165}'.split(',')}")
    protected List<String> i0165Topics;

    @Value("#{'${spring.kafka.topic.i0036}'.split(',')}")
    protected List<String> i0036Topics;

    private static String articleNo = "000000060121084006";

    private static String articleNoDIRC = "000000000022335090";

    private final Map<String, List<String>> messages = new HashMap<>();

    private Price expected;

    private GlnToSapSiteCodeCache glnToSapSiteCodeCache = buildGlnToSapSiteCodeCache();

    private List<ProductCatchweightCache> productCatchweightCacheList = CacheLoaderFactory.getProductCatchweight();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    private final String TEST_NODE_ID = PriceValues.GLN;

    private final String TEST_SAP_SITE_CODE = PriceValues.STORE_ID;

    @BeforeAll
    public static void setUpBeforeClass() throws PriceExtractorException {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
        System.setProperty("spring.kafka.bootstrap-servers", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    // Use this when testing in embedded mongo to put values into the lookup collection
    @BeforeEach
    public void setUpBeforeTest() throws Exception {
        mockReferenceData();
        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
        for (ProductCatchweightCache productCatchweightCache : productCatchweightCacheList) {
            productCatchweightCacheRepository.save(productCatchweightCache);
        }
        cacheLoader.refreshSapSiteCodeToGlnCache();
        cacheLoader.refreshProductCatchweightCache();
    }

    @AfterEach
    public void teardown() {
        priceRepository.deleteById(articleNo);
        priceRepository.deleteById(PriceValues.ARTICLE_NUMBER1);
        priceRepository.deleteById(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT);
        priceRepository.deleteById(articleNoDIRC);
        glnToSapSiteCodeCacheRepository.deleteById(glnToSapSiteCodeCache.getId());
        for (ProductCatchweightCache productCatchweightCache : productCatchweightCacheList) {
            productCatchweightCacheRepository.delete(productCatchweightCache);
        }
        cacheLoader.refreshSapSiteCodeToGlnCache();
        filteredPriceEventsRepository.deleteById(PriceValues.IDOC_NUMBER);
    }

    private void mockM031(final String siteNo, final String nodeId) throws Exception {
        when(m031Service.getPriceListFromSiteRef(siteNo)).thenReturn(nodeId);
    }

    private void mockM032(final String nodeId, final boolean isInM032) throws Exception {
        when(m032Service.contains(nodeId)).thenReturn(isInM032);
    }


    protected void addMessageFromFile(final String topic, final String message) throws PriceExtractorException {
        final String messageFromFile = FileUtils.readFile(message);
        final List<String> topicMessageList = getMessagesToPushForTopic(topic);
        topicMessageList.add(messageFromFile);
        messages.put(topic, topicMessageList);
    }

    protected void processMessages() throws Exception {
        for (final String topic : messages.keySet()) {
            final List<String> messagesForTopic = messages.get(topic);
            for (String messageFromFile : messagesForTopic) {
                Thread.sleep(5000);
                putMessageOnKafka(topic, messageFromFile);
                listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
                listener.resetLatch();
                Thread.sleep(5000);
            }
        }
    }

    private List<String> getMessagesToPushForTopic(final String topic) {
        final List<String> topicMessageList = messages.get(topic);
        return topicMessageList == null ? new ArrayList<>() : topicMessageList;
    }

    private void putMessageOnKafka(final String topic, final String message) throws PriceExtractorException, InterruptedException {
        Thread.sleep(2000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }

    private void mockReferenceData() throws Exception {
        mockOrganisationReferenceData();
        mockPriceListReferenceData();
    }

    protected Price findByArticleNo(final String productId) {
        return priceRepository.findByProductId(productId);
    }

    protected FilteredPriceEvents findByIdocNumber(final String idocNumber) {
        return filteredPriceEventsRepository.findByIdocNumber(idocNumber);
    }

    protected void expect(final Price price) {
        expected = price;
    }

    protected void assertActualIsExpected() {
        final Price actual = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expected, actual);
    }

    protected void assertActualIsExpected(String articleNo) {
        final Price actual = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expected, actual);
    }

    protected void assertForFilteredEvents(String idocNumber, FilteredPriceEvents expected) {
        final FilteredPriceEvents actual = findByIdocNumber(idocNumber);
        assertFilteredEventsHaveSameData(expected, actual);
    }


    protected void addI0165ToCollection() {
        Price price = I0165PriceFactory.buildPrice();
        priceRepository.save(price);
    }

    protected void modifyCatchweightCache(String article, String value) {
        Optional<ProductCatchweightCache> productCatchweightCacheOptional = productCatchweightCacheRepository.findById(article);
        if (productCatchweightCacheOptional.isPresent()) {
            ProductCatchweightCache productCatchweightCache = productCatchweightCacheOptional.get();
            productCatchweightCache.setValue(value);
            productCatchweightCacheRepository.save(productCatchweightCache);
        }
    }

    protected void revertModificationOfCatchweightCache(String article, String value) {
        Optional<ProductCatchweightCache> productCatchweightCacheOptional = productCatchweightCacheRepository.findById(article);
        if (productCatchweightCacheOptional.isPresent()) {
            ProductCatchweightCache productCatchweightCache = productCatchweightCacheOptional.get();
            productCatchweightCache.setValue(value);
            productCatchweightCacheRepository.save(productCatchweightCache);
        }
        cacheLoader.refreshProductCatchweightCache();

    }

    private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
        final Javers javers = JaversBuilder.javers()
                .registerEntity(new EntityDefinition(PriceHierarchy.class, "nodeId", Arrays.asList("lastUpdatedEs")))
                .build();

        final Diff diff = javers.compare(expectedPrice, actualPrice);
        assertThat(diff.getChanges()).hasSize(0);
        assertThat(expectedPrice.getPriceHierarchies().get(0).getLastUpdatedEs()).isCloseTo(actualPrice.getPriceHierarchies().get(0).getLastUpdatedEs(), within(15, ChronoUnit.MINUTES));
    }

    private void assertFilteredEventsHaveSameData(final FilteredPriceEvents expectedPrice, final FilteredPriceEvents actualPrice) {
        final Javers javers = JaversBuilder.javers()
                .registerEntity(new EntityDefinition(FilteredPriceEvents.class, "idocNumber", Arrays.asList("lastUpdatedEs", "offset")))
                .build();

        final Diff diff = javers.compare(expectedPrice, actualPrice);
        assertThat(diff.getChanges()).hasSize(0);
    }

    private void mockOrganisationReferenceData() throws Exception {
        mockM031(PriceValues.SITE_REFERENCE_ORGANISATION, PriceValues.NODE_ID_ORGANISATION);
        mockM032(PriceValues.NODE_ID_ORGANISATION, true);
    }

    private void mockPriceListReferenceData() throws Exception {
        mockM031(PriceValues.SITE_REFERENCE_PRICE_LIST, PriceValues.NODE_ID_PRICE_LIST);
        mockM032(PriceValues.NODE_ID_PRICE_LIST, false);
        mockM031(PriceValues.SITE_REFERENCE_PRICE_LIST_WHOLESALE, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE);
        mockM032(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE, false);
        mockM031(PriceValues.SITE_REFERENCE_PRICE_LIST_WHOLESALE_41, PriceValues.NODE_ID_PRICE_LIST_WHOLESALE_41);
        mockM032(PriceValues.NODE_ID_PRICE_LIST_WHOLESALE_41, false);
        mockM031(PriceValues.SITE_REFERENCE_ZMSP_PRICE_LIST, PriceValues.NODE_ID_ZMSP_PRICE_LIST);
        mockM032(PriceValues.NODE_ID_ZMSP_PRICE_LIST, false);
    }

    private GlnToSapSiteCodeCache buildGlnToSapSiteCodeCache() {
        return PriceFactory.getGlnToSapSiteCodeCache(TEST_NODE_ID, TEST_SAP_SITE_CODE);
    }

}

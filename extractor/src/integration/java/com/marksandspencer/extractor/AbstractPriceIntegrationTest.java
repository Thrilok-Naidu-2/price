package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.exception.PriceExtractorException;
import com.marksandspencer.extractor.factory.M031RecordFactory;
import com.marksandspencer.extractor.factory.M032RecordFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.OrganisationPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.domain.M031;
import com.marksandspencer.utils.middleware.domain.M032;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.metamodel.clazz.EntityDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("integrationTest")
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"})
@DirtiesContext
public abstract class AbstractPriceIntegrationTest {
    @Autowired
    private Listener listener;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private M031Service m031Service;

    @Autowired
    private M032Service m032Service;

    @Autowired
    private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

    @Autowired
    private CacheLoader cacheLoader;

    private static String articleNo = "000000060121084006";

    private static String articleNoDIRC = "000000000022335090";

    private GlnToSapSiteCodeCache glnToSapSiteCodeCache = buildGlnToSapSiteCodeCache();


    @Value("#{'${spring.kafka.topic.i0020}'.split(',')}")
    protected List<String> i0020Topics;

    @Value("#{'${spring.kafka.topic.i2789}'.split(',')}")
    protected List<String> i2789Topics;

    @Value("#{'${spring.kafka.topic.i0165}'.split(',')}")
    protected List<String> i0165Topics;

    @Value("#{'${spring.kafka.topic.i0036}'.split(',')}")
    protected List<String> i0036Topics;

    @Value("${kafka.timeout:10000}")
    private int kafkaTimeout;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private KafkaTemplate<Price, String> template;

    final List<String> priceMessage = new ArrayList<>();

    private KafkaTemplate<Price, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<Price, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    // Use this when testing in embedded mongo to put values into the lookup collection
    @BeforeEach
    public void setUpBeforeTest() {
        template = buildKafkaTemplate();
        prepareM031Service();
        prepareM032Service();
        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
        cacheLoader.refreshSapSiteCodeToGlnCache();
    }

    private void prepareM031Service() {
        final List<M031.M031Record> recordList = new ArrayList<>();
        recordList.add(M031RecordFactory.buildPriceListRecord());
        recordList.add(M031RecordFactory.buildOrganisationRecord());

        m031Service.save(new ArrayList<M031.M031Record>(recordList));
    }

    private void prepareM032Service() {
        M032.M032Record m032Record = M032RecordFactory.buildRecord();
        final List<M032.M032Record> recordList = new ArrayList<>();
        recordList.add(m032Record);

        m032Service.save(new ArrayList<M032.M032Record>(recordList));
    }

    @AfterEach
    public void teardown() {
        priceRepository.deleteById(articleNo);
        priceRepository.deleteById(articleNoDIRC);
        glnToSapSiteCodeCacheRepository.deleteById(glnToSapSiteCodeCache.getId());
        cacheLoader.refreshSapSiteCodeToGlnCache();
    }

    protected void addMessageFromFile(final String message) throws PriceExtractorException {
        final String messageFromFile = FileUtils.readFile(message);
        priceMessage.add(messageFromFile);
    }

    protected void processMessage(String topic) throws Exception {
        for (String messageFromFile : priceMessage) {
            putMessageOnKafka(topic, messageFromFile);
            listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            listener.resetLatch();
            Thread.sleep(5000);
        }
    }

    protected void assertResponseForPriceListPrice() {
        final Price expectedPrice = PriceListPriceFactory.buildPrice();
        final Price actualPrice = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expectedPrice, actualPrice);
    }

    protected void assertResponseForOrganisationPrice() {
        final Price expectedPrice = OrganisationPriceFactory.buildPrice();
        final Price actualPrice = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expectedPrice, actualPrice);
    }

    protected void assertResponseForOrgPriceWithDeactivatedTpr() {
        final Price expectedPrice = OrganisationPriceFactory.buildPriceWithDeactivatedTpr();
        final Price actualPrice = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expectedPrice, actualPrice);
    }

    protected void assertResponseForStorePrice() {
        final Price expectedPrice = StorePriceFactory.buildPrice();
        final Price actualPrice = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expectedPrice, actualPrice);
    }

    protected void assertResponseForStorePriceWithDeactivatedTpr() {
        final Price expectedPrice = StorePriceFactory.buildPriceWithDeactivatedTpr();
        final Price actualPrice = findByArticleNo(articleNo);
        assertObjectsHaveSameData(expectedPrice, actualPrice);
    }

    private void assertObjectsHaveSameData(final Price expectedPrice, final Price actualPrice) {
        final Javers javers =     JaversBuilder.javers()
                .registerEntity(new EntityDefinition(PriceHierarchy.class, "level", Arrays.asList("lastUpdatedEs")))
                .build();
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

    private GlnToSapSiteCodeCache buildGlnToSapSiteCodeCache() {
        return PriceFactory.getGlnToSapSiteCodeCache(PriceValues.GLN, PriceValues.STORE_ID);
    }

}

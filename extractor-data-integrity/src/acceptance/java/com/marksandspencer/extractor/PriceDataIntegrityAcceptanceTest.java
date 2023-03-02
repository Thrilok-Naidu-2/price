package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.price.Assortment;
import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.extractor.domain.persistence.price.Price;
import com.marksandspencer.extractor.domain.persistence.price.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.price.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.price.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.price.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.price.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.price.ReconciliationData;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
public class PriceDataIntegrityAcceptanceTest {

    @Autowired
    PriceRepository priceRepository;

    @Autowired
    FilteredPriceEventsRepository filteredPriceEventsRepository;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 23:59:59", "dd.MM.yyyy HH:mm:ss");

    public static final Instant lastUpdated = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    public static final String idocNumber = "0000001643171631";

    public static final String messageId = "f9549a97909011e880d400001a7619bc";

    public static final List<String> IDOCS_LIST_FROM_SAP = Arrays.asList(idocNumber);


    @BeforeEach
    public void setup() throws Exception {
        priceRepository.save(populatePrice());
        filteredPriceEventsRepository.save(populateFilteredEvents());
        dataIntegrityRepository.saveAll(createDataIntegrityResultsListScheduler());
    }

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
    }

    @Test
    public void testPriceDataIntegrityResult() {
        List<PriceQueryResultSet> priceQueryResultSetList = priceRepository.getPriceDataUpdatedBetweenDates(startTime, endTime, IDOCS_LIST_FROM_SAP);
        assertEquals(priceQueryResultSetList.get(0).getIdocNumber(), idocNumber);
    }

    @Test
    public void testFilteredEventsDataIntegrityResult() {
        List<FilteredPriceEvent> filteredEventsResultSetList = filteredPriceEventsRepository.getFilteredPriceEventsQuery(IDOCS_LIST_FROM_SAP);
        assertEquals(filteredEventsResultSetList.get(0).getIdocNumber(), idocNumber);
        assertEquals(filteredEventsResultSetList.get(0).getAssortmentList().get(0).getFilteredReason(),"Product missing price info");
    }

    @Test
    public void testDataIntegrityScheduler() {
        List<DataIntegrityResult> dataIntegrityResultsList = dataIntegrityRepository.findDataIntegrityResultByLastUpdatedSourceLessThan(LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC));
        assertEquals(2, dataIntegrityResultsList.size());
        List<DataIntegrityResult> dataIntegrityResults = dataIntegrityRepository.findDataIntegrityResultByLastUpdatedSourceLessThan(DataReconciliationHelper.getInstantForDateTime("06.06.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
        assertEquals(1, dataIntegrityResults.size());
    }

    private Price populatePrice() {
        Price price = new Price();
        price.setProductId("000000022492453111");
        price.setCreatedTimeStamp(lastUpdated);
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPrice();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, "05");
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        price.setPriceHierarchies(Arrays.asList(priceHierarchy));
        return price;
    }

    private static PriceHierarchy createPriceHierarchy(PriceEnums.Level level, String nodeId) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setLevel(level);
        priceHierarchy.setNodeId(nodeId);
        return priceHierarchy;
    }

    private static List<PriceByUnitOfPrice> createPriceByUnitOfPrice() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice =  new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(true);
        priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
        priceByUnitOfPrice.setPriceByCurrency(createPriceByCurrencyList());
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }


    private static List<PriceByCurrency> createPriceByCurrencyList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setMergedPriceInfoList(Arrays.asList(createMergedPriceInfoList()));
        priceByCurrency.setCurrency("EUR");
        return Arrays.asList(priceByCurrency);
    }


    private static PriceInfo createMergedPriceInfoList() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(new BigDecimal(1000));
        priceInfo.setUnitQty(1);
        priceInfo.setValidFrom(LocalDate.parse("2018-10-12"));
        priceInfo.setValidTo(LocalDate.parse("2020-11-12"));
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
        priceInfo.setMarkdownIndicator(false);
        priceInfo.setReconciliationData(createReconciliationData());
        return priceInfo;
    }

    private static ReconciliationData createReconciliationData() {
        final ReconciliationData reconciliationData = new ReconciliationData();
        reconciliationData.setIdocNumber(idocNumber);
        reconciliationData.setLastUpdated(lastUpdated);
        reconciliationData.setMessageId(messageId);
        return  reconciliationData;
    }

    private FilteredPriceEvent populateFilteredEvents() {
        FilteredPriceEvent filteredPriceEvent = new FilteredPriceEvent();
        filteredPriceEvent.setIdocNumber(idocNumber);
        filteredPriceEvent.setLastUpdatedSource(lastUpdated);
        List<Assortment> assortmentList = new ArrayList<>();
        Assortment assortment = new Assortment();
        assortment.setArticleNo("000000022492453111");
        assortment.setSiteNo("Z205");
        assortment.setNodeId("05");
        assortment.setFilteredReason("Product missing price info");
        assortmentList.add(assortment);
        filteredPriceEvent.setAssortmentList(assortmentList);
        return filteredPriceEvent;
    }

    public static List<DataIntegrityResult> createDataIntegrityResultsListScheduler() {
        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<DataIntegrityResult>();
        dataIntegrityResults.add(createDataIntegrityResultForScheduler("WBBDLD09", "0000001261206555", "04.07.2018 00:00:00"));
        dataIntegrityResults.add(createDataIntegrityResultForScheduler("WBBDLD09", "0000001261206666", "05.12.2018 00:00:00"));

        return dataIntegrityResults;
    }

    private static DataIntegrityResult createDataIntegrityResultForScheduler(String iDocType, String idocNum, String lastUpdatedSource) {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setLastUpdatedSource(DataReconciliationHelper.getInstantForDateTime(lastUpdatedSource, "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setSourceTransactionId(iDocType + "_" + idocNum);

        return dataIntegrityResult;

    }

}

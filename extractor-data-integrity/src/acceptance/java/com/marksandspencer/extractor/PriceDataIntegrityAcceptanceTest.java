package com.marksandspencer.extractor;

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
import org.junit.ClassRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
@DisplayName("Price Data Integrity Acceptance Test")
public class PriceDataIntegrityAcceptanceTest {

    @Autowired
    PriceRepository priceRepository;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    public static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    public static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("12.10.2018 23:59:59", "dd.MM.yyyy HH:mm:ss");

    public static final Instant lastUpdated = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    public static final String idocNumber = "0000001643171631";

    public static final String messageId = "f9549a97909011e880d400001a7619bc";

    public static final List<String> IDOCS_LIST_FROM_SAP = Arrays.asList(idocNumber);

    @BeforeEach
    public void setup() throws Exception {
        priceRepository.save(populatePrice());
    }

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        System.setProperty("appender", "logstashConsoleAppender");
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
    }

    @Test
    @DisplayName("Test Price Data Integrity Result")
    public void testPriceDataIntegrityResult() {
        List<PriceQueryResultSet> priceQueryResultSetList = priceRepository.getPriceDataUpdatedBetweenDates(startTime, endTime, IDOCS_LIST_FROM_SAP);
        assertEquals(priceQueryResultSetList.get(0).getIdocNumber(), idocNumber);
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
        PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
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
        return reconciliationData;
    }
}

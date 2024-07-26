package com.marksandspencer.dataextract;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.helper.FileUtils;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.junit.jupiter.api.Disabled;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
@Disabled
public class ParallelPriceRetailDeltaDataextractIntegrationTest extends AbstractParallelPriceRetailDataextractTest {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retail/deltas?nodeId=1000&includeStorePrice=false&updatedSince=2018-09-02T00:00:00.000Z";

    private static final String DATA_EXTRACT_PATH_STORE_PRICE = "/api/prices/v1/dataextract/retail/deltas?nodeId=21&includeStorePrice=true&updatedSince=2018-09-02T00:00:00.000Z";

    private static final String DATA_EXTRACT_PATH_STORE_ORGANIZATION_PRICE = "/api/prices/v1/dataextract/retail/deltas?nodeId=1000&includeStorePrice=true&updatedSince=2018-09-02T00:00:00.000Z";

    private static final String DATA_EXTRACT_PATH_BASE_PRICE = "/api/prices/v1/dataextract/retail/basePrices?nodeId=1000";

    private static final String EXPECTED_JSON = "retailDelta_extract.json";

    private final org.slf4j.Logger logger = LoggerFactory.getLogger(this.getClass());

    private String testDate = "2018-08-31";

    private String testDate1 = "2018-08-15";

    @Autowired
    private RetailPriceRepository retailPriceRepository;

    @Override
    protected String getDataExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected String getDataExtractStorePath() {
        return DATA_EXTRACT_PATH_STORE_PRICE;
    }

    @Override
    protected String getDataExtractStoreOrganizationPath() {
        return DATA_EXTRACT_PATH_STORE_ORGANIZATION_PRICE;
    }

    @Override
    protected String getDataExtractBasePricePath() {
        return DATA_EXTRACT_PATH_BASE_PRICE;
    }

    @Override
    protected String getExpectedJsonPath() {
        return EXPECTED_JSON;
    }


    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(1));

        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(2), PriceEnums.PriceType.MERGED_PRICE);
        assertTrue((asList(prices).contains(mappedPrice)));
    }


    protected void assertContentValues(String blobContent) throws IOException, JSONException {
        ObjectMapper mapper = new ObjectMapper();

        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(1));
        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(2), PriceEnums.PriceType.MERGED_PRICE);
        assertTrue((asList(prices).contains(mappedPrice)));
        String expected = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expected, blobContent, JSONCompareMode.NON_EXTENSIBLE);
    }

    protected void assertStoreContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(1));

        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(2), PriceEnums.PriceType.MERGED_PRICE);
        if (logger.isInfoEnabled()) {
            logger.info("prices {}" , prices[0].getPriceHierarchies());
            logger.info("price {}" , mappedPrice.getPriceHierarchies().get(1));
        }
        assertTrue(prices[0].getPriceHierarchies().contains(mappedPrice.getPriceHierarchies().get(1)));
    }

    protected void createTestPrices(final int number, final String idBase, String nodeId) {
        LocalDate dateAfter = LocalDate.parse(testDate);
        Instant instantUpdated = null;
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            dateAfter = dateAfter.plusDays(index);
            instantUpdated = dateAfter.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
            price.getPriceHierarchies().get(0).setLastUpdatedEs(instantUpdated);
            retailPriceRepository.save(price);
        }
        RetailPrice extraProductPrice = PriceFactory.createSinglePriceListPrice(idBase + (number + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
        LocalDate earlierDate = LocalDate.parse(testDate1);
        extraProductPrice.getPriceHierarchies().get(0).setLastUpdatedEs(earlierDate.atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        RetailPrice dummyProductPrice = PriceFactory.createSinglePriceListPrice(null, "09", PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
        dummyProductPrice.getPriceHierarchies().get(0).setLastUpdatedEs(instantUpdated);
        extraProductPrice.getPriceHierarchies().addAll(dummyProductPrice.getPriceHierarchies());
        retailPriceRepository.save(extraProductPrice);

    }

    @Override
    protected void createTestPricesForBasePrice(int number, String idBase, String nodeId) {
        String originalNodeId = nodeId;
        for (int index = 0; index < number; index++) {
            if (index == 0 || index == 1) {
                nodeId = "01";
            } else {
                nodeId = originalNodeId;
            }
            RetailPrice price = PriceFactory.createSinglePriceListPriceWithTprMergedPrice(idBase + (index + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0, index % 2 == 0);
            retailPriceRepository.save(price);
        }
    }

    protected void createTestStorePricesAndRetailPrice(final int number, final String idBase, final String nodeId, final String storeId) {
        LocalDate dateAfter = LocalDate.parse(testDate);
        for (int index = 0; index < number; index++) {
            dateAfter = dateAfter.plusDays(index);
            RetailPrice price = PriceFactory.createPriceListPriceAndStorePrice(idBase + (index + 1), nodeId, storeId, dateAfter, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            retailPriceRepository.save(price);
        }
        retailPriceRepository.save(PriceFactory.createTprStorePrice(idBase + 20, dateAfter, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKA0));
        LocalDate earlierDate = LocalDate.parse(testDate1);
        RetailPrice twoHierarchyProductPrice = PriceFactory.createPriceListPriceAndStorePrice(idBase + 25, nodeId, storeId, earlierDate, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
        RetailPrice dummyProductPrice = PriceFactory.createTprStorePrice(null, dateAfter, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
        dummyProductPrice.getPriceHierarchies().get(0).setNodeId("1004");
        twoHierarchyProductPrice.getPriceHierarchies().add(dummyProductPrice.getPriceHierarchies().get(0));
        retailPriceRepository.save(twoHierarchyProductPrice);
    }

    protected void createMultiUomTestPrices(final int number, final String idBase, String nodeId) {
        LocalDate dateAfter = LocalDate.parse(testDate);
        for (int index = 0; index < number; index++) {
            dateAfter = dateAfter.plusDays(index);
            RetailPrice price = PriceFactory.createSinglePriceListMultiUomPrice(idBase + (index + 1), nodeId, dateAfter, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            retailPriceRepository.save(price);
        }
        RetailPrice extraProductPrice = PriceFactory.createSinglePriceListPrice(idBase + (number + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
        LocalDate earlierDate = LocalDate.parse(testDate1);
        extraProductPrice.getPriceHierarchies().get(0).setLastUpdatedEs(earlierDate.atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        retailPriceRepository.save(extraProductPrice);
    }

    protected void assertActualIsExpected(String blobContent) throws IOException, JSONException {
        String expected = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expected, blobContent, JSONCompareMode.NON_EXTENSIBLE);
    }
}
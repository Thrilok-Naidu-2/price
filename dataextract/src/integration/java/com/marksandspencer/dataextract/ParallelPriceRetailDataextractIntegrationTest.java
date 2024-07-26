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
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled
public class ParallelPriceRetailDataextractIntegrationTest extends AbstractParallelPriceRetailDataextractTest {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retail?nodeId=1000";

    private static final String DATA_EXTRACT_PATH_STORE_PRICE = "/api/prices/v1/dataextract/retail?nodeId=21&includeStorePrice=true";

    private static final String DATA_EXTRACT_PATH_STORE_ORGANIZATION_PRICE = "/api/prices/v1/dataextract/retail?nodeId=1000&includeStorePrice=true";

    private static final String DATA_EXTRACT_PATH_BASE_PRICE = "/api/prices/v1/dataextract/retail/basePrices?nodeId=1000";

    private static final String EXPECTED_JSON = "retailprice_extract.json";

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
        assertThat(prices.length, equalTo(3));
        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(0), PriceEnums.PriceType.MERGED_PRICE);
        assertTrue((asList(prices).contains(mappedPrice)));

    }


    protected void assertContentValues(String blobContent) throws IOException, JSONException {
        ObjectMapper mapper = new ObjectMapper();

        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);
        assertThat(prices.length, equalTo(3));
        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(0), PriceEnums.PriceType.MERGED_PRICE);
        assertTrue((asList(prices).contains(mappedPrice)));
        String expected = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expected, blobContent, JSONCompareMode.NON_EXTENSIBLE);
    }

    protected void assertActualIsExpected(String blobContent) throws IOException, JSONException {
        String expected = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expected, blobContent, JSONCompareMode.NON_EXTENSIBLE);
    }

    protected void createTestPrices(final int number, final String idBase, String nodeId) {
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            retailPriceRepository.save(price);
        }
    }

    @Override
    protected void createTestPricesForBasePrice(int number, String idBase, String nodeId) {
        String nodeIdForProduct;
        for (int index = 0; index < number; index++) {
            if (index < 2) {
                nodeIdForProduct = "01";
            } else {
                nodeIdForProduct = nodeId;
            }
            RetailPrice price = PriceFactory.createSinglePriceListPriceWithTprMergedPrice(idBase + (index + 1), nodeIdForProduct, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0, index % 2 == 0);
            retailPriceRepository.save(price);
        }
    }

    protected void createTestStorePricesAndRetailPrice(final int number, final String idBase, final String nodeId, final String storeNodeId) {
        LocalDate dateAfter = LocalDate.parse("2018-08-31");
        for (int index = 0; index < number; index++) {
            dateAfter = dateAfter.plusDays(index);
            RetailPrice price = PriceFactory.createPriceListPriceAndStorePrice(idBase + (index + 1), nodeId, storeNodeId, dateAfter, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            retailPriceRepository.save(price);
        }
        retailPriceRepository.save(PriceFactory.createTprStorePrice(idBase + 20, dateAfter, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKA0));
    }

    protected void createMultiUomTestPrices(final int number, final String idBase, String nodeId) {
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListMultiUomPrice(idBase + (index + 1), nodeId, null, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            retailPriceRepository.save(price);
        }
    }

}
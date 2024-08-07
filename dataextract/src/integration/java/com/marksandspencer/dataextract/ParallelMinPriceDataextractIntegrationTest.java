package com.marksandspencer.dataextract;


import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.helper.FileUtils;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ParallelMinPriceDataextractIntegrationTest extends AbstractParallelMinPriceDataextract {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/minPrice?nodeId=A9";

    private static final String EXPECTED_JSON = "minPrice_extract.json";

    @Autowired
    private RetailPriceRepository retailPriceRepository;

    @Override
    protected String getDataExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected String getExpectedJsonPath() {
        return EXPECTED_JSON;
    }

    protected void assertContentValues(String blobContent) throws JSONException {
        String expected = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expected, blobContent, JSONCompareMode.NON_EXTENSIBLE);
    }


    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(4));

        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(0), PriceEnums.PriceType.MERGED_PRICE);
        assertTrue((asList(prices).contains(mappedPrice)));
    }

    protected void createTestPrices(final int number, final String idBase, String nodeId) {
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            retailPriceRepository.save(price);
        }
        RetailPrice minPrice = PriceFactory.createSinglePriceListPrice(idBase + 4, nodeId, PriceEnums.ConditionType.MinPrice, PriceEnums.ConditionTypeSap.ZMSP);
        retailPriceRepository.save(minPrice);
    }

}


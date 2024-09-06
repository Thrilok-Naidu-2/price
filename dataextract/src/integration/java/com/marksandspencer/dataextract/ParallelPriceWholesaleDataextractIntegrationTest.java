package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.helper.FileUtils;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ParallelPriceWholesaleDataextractIntegrationTest extends AbstractParallelPriceWholesaleDataextract {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesale?nodeId=88";

    private static final String EXPECTED_JSON = "wholeSale_extract.json";

    @Autowired
    private WholesalePriceRepository wholesalePriceRepository;

    private WholesalePrice wholesalePrice;

    @Override
    protected String getDataExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected String getExpectedJsonPath() {
        return EXPECTED_JSON;
    }


    protected void createTestPrices(final int number, final String idBase, final Collection<WholesalePrice> wholesalePrices) {
        for (int index = 0; index < number; index++) {
            wholesalePrice = PriceFactory.createDefaultWholesalePrice(idBase + (index + 1), LocalDate.of(2019, 03, 8).plusDays(2), PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            wholesalePriceRepository.save(wholesalePrice);
            wholesalePrices.add(wholesalePrice);
        }
    }

    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[].class);

        assertThat(prices.length, equalTo(3));

        List<WholesalePrice> wholesalePrices = wholesalePriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = PriceMapper.mapWholesalePrice(wholesalePrices.get(0), PriceEnums.PriceType.MERGED_PRICE);
        assertTrue((asList(prices).contains(mappedPrice)));
    }

    @Override
    protected void assertContentValues(String blobContent) throws JSONException {
        String expected = FileUtils.getJsonFromFile(getExpectedJsonPath()).toString();
        JSONAssert.assertEquals(expected, blobContent, JSONCompareMode.NON_EXTENSIBLE);

    }

}
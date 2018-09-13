package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class ParallelPriceWholesaleDataextractIntegrationTest extends AbstractParallelPriceWholesaleDataextract {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesale?nodeId=88";

    @Autowired
    private WholesalePriceRepository wholesalePriceRepository;

    private WholesalePrice wholesalePrice;

    @Override
    protected String getDataExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    protected WholesalePrice createTestWholesalePrice(final String id, int index) {
        wholesalePrice = PriceFactory.createDefaultWholesalePrice(id, LocalDate.now().plusDays(2));
        return wholesalePriceRepository.save(wholesalePrice);
    }

    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[].class);

        assertThat(prices.length, equalTo(3));

        List<WholesalePrice> wholesalePrices = wholesalePriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = PriceMapper.mapWholesalePrice(wholesalePrices.get(0));
        assertTrue((asList(prices).contains(mappedPrice)));
    }

}
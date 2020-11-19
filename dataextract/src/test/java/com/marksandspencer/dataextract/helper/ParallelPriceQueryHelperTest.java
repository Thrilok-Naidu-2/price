package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.testdata.QueryFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;


@ExtendWith(MockitoExtension.class)
public class ParallelPriceQueryHelperTest {

    @InjectMocks
    ParallelPriceQueryHelper parallelPriceQueryHelper;

    PriceRequest priceRequest;

    private final String priceListId = "1000";

    private final String priceListIdWithQuotes = "'1000'";

    @BeforeEach
    public void setUp() {
        priceRequest = new PriceRequest();
    }

    @Test
    public void testQueryForMergedPricePriceListId() {
        String actualQuery = whenMergedPricePriceListIdQueryMethodInvoked();
        String expectedQuery = QueryFactory.getQueryForPriceListId(priceListId, PriceEnums.PriceType.MERGED_PRICE);
        thenAsserDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    public void testQueryForSalePricePriceListId() {
        String actualQuery = whenSalePricePriceListIdQueryMethodInvoked();
        String expectedQuery = QueryFactory.getQueryForPriceListId(priceListId, PriceEnums.PriceType.BASE_PRICE);
        thenAsserDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    public void testQueryForRetailMergedPricePriceListIdAndStoreId() {
        String actualQuery = whenPriceListIdAndStoreIdQueryMethodInvoked();
        String expectedQuery = QueryFactory.getQueryForPriceListIdAndStoreId(priceListIdWithQuotes);
        thenAsserDbQueryIsAsExpected(expectedQuery , actualQuery);
    }

    @Test
    public void testQueryForCostPrice() {
        String actualQuery = whenCostPriceMethodInvoked();
        String expectedQuery = QueryFactory.getCostPriceQuery();
        thenAsserDbQueryIsAsExpected(expectedQuery , actualQuery);
    }

    private void thenAsserDbQueryIsAsExpected(String expectedQuery, String actualQuery) {
        assertThat(actualQuery, is(expectedQuery));
    }

    private String whenMergedPricePriceListIdQueryMethodInvoked() {
        return parallelPriceQueryHelper.getQueryForPriceListId(priceListId, PriceEnums.PriceType.MERGED_PRICE);
    }

    private String whenSalePricePriceListIdQueryMethodInvoked() {
        return parallelPriceQueryHelper.getQueryForPriceListId(priceListId, PriceEnums.PriceType.BASE_PRICE);
    }

    private String whenPriceListIdAndStoreIdQueryMethodInvoked() {
        return parallelPriceQueryHelper.getQueryForPriceListIdAndStoreIds(priceListIdWithQuotes, PriceEnums.PriceType.MERGED_PRICE);
    }

    private String whenCostPriceMethodInvoked() {
        return parallelPriceQueryHelper.getQueryForCostPrice();
    }

}

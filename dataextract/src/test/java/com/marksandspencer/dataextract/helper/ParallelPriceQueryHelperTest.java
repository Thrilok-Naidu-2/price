package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.testdata.QueryFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("Parallel Price Query Helper Test")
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
    @DisplayName("Test Query For Price List Id")
    public void testQueryForPriceListId() {
        String actualQuery = whenPriceListIdQueryMethodInvoked();
        String expectedQuery = QueryFactory.getQueryForPriceListId(priceListId);
        thenAsserDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    @DisplayName("Test Query For Price List Id And Store Id")
    public void testQueryForPriceListIdAndStoreId() {
        String actualQuery = whenPriceListIdAndStoreIdQueryMethodInvoked();
        String expectedQuery = QueryFactory.getQueryForPriceListIdAndStoreId(priceListIdWithQuotes);
        thenAsserDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    @DisplayName("Test Query For Cost Price")
    public void testQueryForCostPrice() {
        String actualQuery = whenCostPriceMethodInvoked();
        String expectedQuery = QueryFactory.getCostPriceQuery();
        thenAsserDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    private void thenAsserDbQueryIsAsExpected(String expectedQuery, String actualQuery) {
        assertThat(actualQuery, is(expectedQuery));
    }

    private String whenPriceListIdQueryMethodInvoked() {
        return parallelPriceQueryHelper.getQueryForPriceListId(priceListId, PriceEnums.PriceType.MERGED_PRICE);
    }

    private String whenPriceListIdAndStoreIdQueryMethodInvoked() {
        return parallelPriceQueryHelper.getQueryForPriceListIdAndStoreIds(priceListIdWithQuotes, PriceEnums.PriceType.MERGED_PRICE);
    }

    private String whenCostPriceMethodInvoked() {
        return parallelPriceQueryHelper.getQueryForCostPrice();
    }
}

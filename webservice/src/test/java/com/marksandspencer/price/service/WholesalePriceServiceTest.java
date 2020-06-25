package com.marksandspencer.price.service;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.service.impl.WholesalePriceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// TODO These tests have grown very large, making them hard to read and maintain. Refactor required!
@DisplayName("Wholesale Price Service Test")
public class WholesalePriceServiceTest {

    private static final String PRODUCT_ID = "123400";

    private static com.marksandspencer.price.domain.WholesalePrice WHOLESALEPRICE;

    private static LocalDate START_DATE;

    private static LocalDate END_DATE;

    private PriceRetriever priceRetriever = mock(PriceRetriever.class);

    private WholesalePriceRepository wholesalePriceRepository = mock(WholesalePriceRepository.class);

    private final PriceHelper pricehelper = mock(PriceHelper.class);

    private final PriceRetrieverFactory priceRetrieverFactory = mock(PriceRetrieverFactory.class);

    private final WholesalePriceImpl wholesalePrice = new WholesalePriceImpl(wholesalePriceRepository, pricehelper, priceRetrieverFactory);

    private static final String OUTLET_NODE_ID = "05";

    @BeforeEach
    public void setup() {
        WHOLESALEPRICE = PriceFactory.getWholesalePrice();
        START_DATE = WHOLESALEPRICE.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom();
        END_DATE = WHOLESALEPRICE.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo();
        when(priceRetrieverFactory.getPriceRetriever(any(PriceEnums.Level.class), anyBoolean())).thenReturn(priceRetriever);
    }

    @Test
    @DisplayName("Should Get Price By Product Id And Exact Start Date And Exact End Date Price Hierarchy")
    public void shouldGetPriceByProductIdAndExactStartDateAndExactEndDatePriceHierarchy() {
        mockPriceRetrieverResponseForPrice();
        final List<com.marksandspencer.price.domain.PriceInfo> ORIG_PRICE = WHOLESALEPRICE.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();
        // need to expect certain number of price lists
        Assertions.assertTrue(ORIG_PRICE.size() > 1, "Test is not good enough since not filtering multiple lists");
        final com.marksandspencer.price.domain.mapper.objects.Price price = wholesalePrice.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);
        final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0);
        assertNotNull(price);
        assertThat(price.getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.PRICELIST));
        assertThat(price.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
        assertNotEquals(ORIG_PRICE.size(), price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size(), "Filtering the list so expect a different number of prices than original product");
        assertEquals(1, price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size(), "We know how many price lists we are expecting");
        assertThat(priceInfo.getAmount(), is(ORIG_PRICE.get(1).getAmount()));
        assertThat(priceInfo.getValidFrom(), is(ORIG_PRICE.get(1).getValidFrom()));
        assertThat(priceInfo.getValidTo(), is(ORIG_PRICE.get(1).getValidTo()));
    }

    @Test
    @DisplayName("Should Get Price Product Id And Earlier Start Date And Later End Date Price Hierarchy")
    public void shouldGetPriceProductIdAndEarlierStartDateAndLaterEndDatePriceHierarchy() {
        LocalDate earlierStartDate = LocalDate.parse("2017-04-18");
        LocalDate laterEndDate = LocalDate.parse("2021-05-08");
        mockPriceRetrieverResponseForPrice();
        final List<com.marksandspencer.price.domain.PriceInfo> ORIG_PRICE = WHOLESALEPRICE.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();
        // need to expect certain number of price lists
        Assertions.assertTrue(ORIG_PRICE.size() > 1, "Test is not good enough since not filtering multiple lists");
        final com.marksandspencer.price.domain.mapper.objects.Price price = wholesalePrice.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, earlierStartDate, laterEndDate);
        final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0);
        assertNotNull(price);
        assertThat(price.getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.PRICELIST));
        assertThat(price.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
        assertEquals(ORIG_PRICE.size(), price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size(), "Not filtering the list so expect the same number of prices to the original product");
        assertEquals(2, price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size(), "We know how many price lists we are expecting");
        assertThat(priceInfo.getAmount(), is(ORIG_PRICE.get(0).getAmount()));
        assertThat(priceInfo.getValidFrom(), is(ORIG_PRICE.get(0).getValidFrom()));
        assertThat(priceInfo.getValidTo(), is(ORIG_PRICE.get(0).getValidTo()));
        assertThat(price.getPriceHierarchies().get(1).getPriceByCurrency().get(0).getPriceInfoList().get(1).getAmount(), is(ORIG_PRICE.get(1).getAmount()));
        assertThat(price.getPriceHierarchies().get(1).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom(), is(ORIG_PRICE.get(1).getValidFrom()));
        assertThat(price.getPriceHierarchies().get(1).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo(), is(ORIG_PRICE.get(1).getValidTo()));
    }

    @Test
    @DisplayName("Should Get Price Not Found For Unavailable Price By Product Id And Price Hierarchy")
    public void shouldGetPriceNotFoundForUnavailablePriceByProductIdAndPriceHierarchy() {
        assertThrows(NoPriceFoundException.class, () -> {
            mockPriceRetrieverResponseForNoPrice();
            wholesalePrice.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);
        });
    }

    private void mockPriceRetrieverFactory() {
        when(priceRetrieverFactory.getPriceRetriever(any(), anyBoolean())).thenReturn(priceRetriever);
    }

    private void mockPriceRetrieverResponseForPrice() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getWholesalePrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(WHOLESALEPRICE);
    }

    private void mockPriceRetrieverResponseForNoPrice() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getWholesalePrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(null);
    }
}

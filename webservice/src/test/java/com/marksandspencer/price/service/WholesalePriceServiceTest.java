
package com.marksandspencer.price.service;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.mapper.objects.PriceInfo;
import com.marksandspencer.price.domain.wholesaleprice.WholesalePrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.service.impl.WholesalePriceImpl;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static junit.framework.TestCase.assertTrue;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertEquals;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// TODO These tests have grown very large, making them hard to read and maintain. Refactor required!
public class WholesalePriceServiceTest {

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private static final String PRODUCT_ID_3 = "1211";

    private final List<String> productsIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String CURRENCY = "EUR";

    private static final String CURRENCY2 = "GBP";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    private static WholesalePrice PRICE_1;

    private static WholesalePrice PRICE_2;

    private static com.marksandspencer.price.domain.wholesaleprice.WholesalePrice PRICE;

    private static Price PRICE_MULTIPLE_CURRENCIES;

    private static Price PRICE_MULTIPLE_UNIT_OF_PRICES;

    private static Price ORGANISATION_PRICE;

    private static Price STORE_PRICE_MULTIPLE_CURRENCIES;

    private static LocalDate START_DATE;

    private static LocalDate END_DATE;

    private PriceRetriever priceRetriever = mock(PriceRetriever.class);

    private WholesalePriceRepository wholesalePriceRepository = mock(WholesalePriceRepository.class);

    private final PriceHelper pricehelper = mock(PriceHelper.class);

    private final PriceRetrieverFactory priceRetrieverFactory = mock(PriceRetrieverFactory.class);

    private final WholesalePriceImpl wholesalePrice = new WholesalePriceImpl(wholesalePriceRepository, pricehelper, priceRetrieverFactory);

    private static final String OUTLET_NODE_ID = "05";

    private static final String STORE_NODE_ID = "0000012345";

    @Before
    public void setup() {
        PRICE_1 = PriceFactory.getWholesalePrice();
        PRICE_2 = PriceFactory.getWholesalePrice();
        PRICE = PriceFactory.getWholesalePrice();
        START_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom();
        END_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo();

        when(priceRetrieverFactory.getPriceRetriever(any(PriceEnums.Level.class), anyBoolean())).thenReturn(priceRetriever);
    }


    @Test
    public void shouldGetPriceByProductIdAndExactStartDateAndExactEndDatePriceHierarchy() {
        mockPriceRetrieverResponseForPrice();

        final List<com.marksandspencer.price.domain.PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();

        // need to expect certain number of price lists
        assertTrue("Test is not good enough since not filtering multiple lists", ORIG_PRICE.size() > 1);

        final com.marksandspencer.price.domain.mapper.objects.Price price = wholesalePrice.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);

        final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0);

        assertNotNull(price);
        assertThat(price.getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.PRICELIST));
        assertThat(price.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
        assertNotEquals("Filtering the list so expect a different number of prices than original product", ORIG_PRICE.size(), price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
        assertEquals("We know how many price lists we are expecting", 1, price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
        assertThat(priceInfo.getAmount(), is(ORIG_PRICE.get(1).getAmount()));
        assertThat(priceInfo.getValidFrom(), is(ORIG_PRICE.get(1).getValidFrom()));
        assertThat(priceInfo.getValidTo(), is(ORIG_PRICE.get(1).getValidTo()));
    }

    @Test
    public void shouldGetPriceProductIdAndEarlierStartDateAndLaterEndDatePriceHierarchy() {
        LocalDate earlierStartDate = LocalDate.parse("2017-04-18");
        LocalDate laterEndDate = LocalDate.parse("2021-05-08");

        mockPriceRetrieverResponseForPrice();

        final List<com.marksandspencer.price.domain.PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();

        // need to expect certain number of price lists
        assertTrue("Test is not good enough since not filtering multiple lists", ORIG_PRICE.size() > 1);

        final com.marksandspencer.price.domain.mapper.objects.Price price = wholesalePrice.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, earlierStartDate, laterEndDate);

        final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0);

        assertNotNull(price);
        assertThat(price.getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.PRICELIST));
        assertThat(price.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
        assertEquals("Not filtering the list so expect the same number of prices to the original product", ORIG_PRICE.size(), price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
        assertEquals("We know how many price lists we are expecting", 2, price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
        assertThat(priceInfo.getAmount(), is(ORIG_PRICE.get(0).getAmount()));
        assertThat(priceInfo.getValidFrom(), is(ORIG_PRICE.get(0).getValidFrom()));
        assertThat(priceInfo.getValidTo(), is(ORIG_PRICE.get(0).getValidTo()));
        assertThat(price.getPriceHierarchies().get(1).getPriceByCurrency().get(0).getPriceInfoList().get(1).getAmount(), is(ORIG_PRICE.get(1).getAmount()));
        assertThat(price.getPriceHierarchies().get(1).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom(), is(ORIG_PRICE.get(1).getValidFrom()));
        assertThat(price.getPriceHierarchies().get(1).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo(), is(ORIG_PRICE.get(1).getValidTo()));
    }



    @Test(expected = NoPriceFoundException.class)
    public void shouldGetPriceNotFoundForUnavailablePriceByProductIdAndPriceHierarchy() {
        mockPriceRetrieverResponseForNoPrice();
        wholesalePrice.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);
    }

    private void mockPriceRetrieverFactory() {
        when(priceRetrieverFactory.getPriceRetriever(any(), anyBoolean())).thenReturn(priceRetriever);
    }

    private void mockPriceRetrieverResponseForPrice() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getWholesalePrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE);
    }

    private void mockPriceRetrieverResponseForNoPrice() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getWholesalePrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(null);
    }

   /* @Test
    public void shouldGetPriceByProductIdAndNodeId() {
        when(priceRetrieverFactory.getPriceRetriever(any(), anyBoolean())).thenReturn(priceRetriever);

        final List<com.marksandspencer.price.domain.PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();

        // need to expect certain number of price lists
        assertTrue("Test is not good enough since not filtering multiple lists", ORIG_PRICE.size() > 1);

        final com.marksandspencer.price.domain.mapper.objects.Price price = wholesalePrice.getWholesalePrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);

        final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0);

        assertNotNull(price);
        assertThat(price.getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.PRICELIST));
        assertThat(price.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
        assertNotEquals("Filtering the list so expect a different number of prices than original product", ORIG_PRICE.size(), price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
        assertEquals("We know how many price lists we are expecting", 1, price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
        assertThat(priceInfo.getAmount(), is(ORIG_PRICE.get(1).getAmount()));
        assertThat(priceInfo.getValidFrom(), is(ORIG_PRICE.get(1).getValidFrom()));
        assertThat(priceInfo.getValidTo(), is(ORIG_PRICE.get(1).getValidTo()));
    }*/


}


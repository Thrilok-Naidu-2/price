package com.marksandspencer.price.service;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.PriceInfo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.isOneOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// TODO These tests have grown very large, making them hard to read and maintain. Refactor required!
public class PriceServiceTest {

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private static final String PRODUCT_ID_3 = "1211";

    private final List<String> productsIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String CURRENCY = "EUR";

	private static final String CURRENCY2 = "GBP";

	private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    private static RetailPrice PRICE_1;

    private static RetailPrice PRICE_2;

	private static RetailPrice PRICE_MULTIPLE_CURRENCIES;

	private static RetailPrice PRICE_MULTIPLE_UNIT_OF_PRICES;

    private static RetailPrice ORGANISATION_PRICE;

	private static RetailPrice STORE_PRICE_MULTIPLE_CURRENCIES;

    private static LocalDate START_DATE;

    private static LocalDate END_DATE;

    private PriceRetriever priceRetriever = mock(PriceRetriever.class);

    private PriceRepository priceRepository = mock(PriceRepository.class);

    private final PriceHelper pricehelper = mock(PriceHelper.class);

    private final PriceRetrieverFactory priceRetrieverFactory = mock(PriceRetrieverFactory.class);

    private PriceConfig priceConfig = mock(com.marksandspencer.price.configuration.PriceConfig.class);

    private final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository, pricehelper, priceRetrieverFactory, priceConfig);

    private static final String OUTLET_NODE_ID = "05";

    private static final String STORE_NODE_ID = "0000012345";




    @Before
    public void setup() {
        PRICE_1 = PriceFactory.getPrice();
        PRICE_2 = PriceFactory.getPrice(PRODUCT_ID_2);
        ORGANISATION_PRICE = PriceFactory.getOrganisationPrice(PRODUCT_ID_3);
		PRICE_MULTIPLE_CURRENCIES = PriceFactory.getPriceWithMultipleCurrencies();
		PRICE_MULTIPLE_UNIT_OF_PRICES = PriceFactory.getPriceWithMultipleUnitOfPrices();
		STORE_PRICE_MULTIPLE_CURRENCIES = PriceFactory.getStorePriceWithMultipleCurrencies(PRODUCT_ID, PriceEnums.Level.STORE, STORE_NODE_ID);
        START_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom();
        END_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo();

        when(priceRetrieverFactory.getPriceRetriever(any(PriceEnums.Level.class), anyBoolean())).thenReturn(priceRetriever);
    }

    @Test
    public void shouldGetPriceListing() {
        final Page<RetailPrice> pagePrice = new PageImpl<>(Collections.singletonList(PRICE_1));
        when(priceRepository.findAll(defaultPageRequest)).thenReturn(pagePrice);

        final Page<PriceListing> listing = priceService.getPricesListings(defaultPageRequest);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
    }

    @Test
    public void shouldGetPriceByProductId() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(PRICE_1);

        final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID);

        assertNotNull(price);
        assertThat(price.getProductId(), is(PRODUCT_ID));
        final com.marksandspencer.price.domain.mapper.objects.PriceByCurrency priceByCurrency = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0);
		final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = priceByCurrency.getPriceInfoList().get(0);

		assertThat(priceByCurrency.getCurrency(), is(CURRENCY));
		assertThat(priceInfo.getValidFrom(), isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom(),
                PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom()));
		assertThat(priceInfo.getValidTo(), isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidTo(),
                PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo()));
		String amount1 = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getAmount();
		String amount2 = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getAmount();

		assertThat(priceInfo.getAmount(),
                isOneOf(amount1, amount2));
    }

	@Test
	public void shouldGetPriceByProductIdWithMultipleUnitOfPrices() {
		when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(PRICE_MULTIPLE_UNIT_OF_PRICES);
		final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID);

		assertNotNull(price);
		assertThat(price.getProductId(), is(PRODUCT_ID));
		final com.marksandspencer.price.domain.mapper.objects.PriceHierarchy priceHierarchy = price.getPriceHierarchies().get(0);
		final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0);

		// Asserting the priceInfo size of only active UOMs in priceByUnitofPrice List
		assertThat(priceHierarchy.getPriceByCurrency().get(0).getPriceInfoList().size(), is(2));
		assertThat(priceHierarchy.getPriceByCurrency().get(0).getPriceInfoList().get(0).getUnitOfPrice(), is(PriceEnums.UnitOfPrice.EA));

		assertThat(priceInfo.getValidFrom(), is(PRICE_MULTIPLE_UNIT_OF_PRICES.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom()));
		assertThat(priceInfo.getValidTo(), is(PRICE_MULTIPLE_UNIT_OF_PRICES.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidTo()));
		assertThat(priceInfo.getAmount(),
				is(PRICE_MULTIPLE_UNIT_OF_PRICES.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getAmount()));
	}


	@Test
	public void shouldGetPriceByProductIdWithMultipleCurrencies() {
		when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(PRICE_MULTIPLE_CURRENCIES);
		final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID);

		assertNotNull(price);
		assertThat(price.getProductId(), is(PRODUCT_ID));
        final List<com.marksandspencer.price.domain.mapper.objects.PriceByCurrency> priceByCurrencyList = price.getPriceHierarchies().get(0).getPriceByCurrency();
        final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0);
		assertThat(priceByCurrencyList.get(0).getCurrency(), is(CURRENCY2));
		assertThat(priceByCurrencyList.get(1).getCurrency(), is(CURRENCY));

		assertThat(priceInfo.getValidFrom(), is(PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom()));
		assertThat(priceInfo.getValidTo(), is(PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidTo()));
		String amount1 = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getAmount();
		String amount2 = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getAmount();
		assertThat(priceInfo.getAmount(),
				isOneOf(amount1, amount2));
	}

    @Test
    public void shouldGetPriceByProductIdAndExactStartDateAndExactEndDatePriceHierarchy() {
        mockPriceRetrieverResponseForPrice();

        final List<PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();

        // need to expect certain number of price lists
        assertTrue("Test is not good enough since not filtering multiple lists", ORIG_PRICE.size() > 1);

        final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);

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

        final List<PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();

        // need to expect certain number of price lists
        assertTrue("Test is not good enough since not filtering multiple lists", ORIG_PRICE.size() > 1);

        final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, earlierStartDate, laterEndDate);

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

    @Test
    public void shouldGetPricesByProductIdsAndPricehierarchyAndNoDates() {
        mockPriceRetrieverResponseForPrices();

        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);

        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndStartdateAndEndDateAndPriceHierarchy() {
        mockPriceRetrieverResponseForPrices();

        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);

        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetCurrentPrice() {
        mockCurrentPriceRetrieverResponseForPrices();

        final com.marksandspencer.price.domain.mapper.objects.current.Price price = priceService.getCurrentPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, START_DATE);

        assertNotNull(price);
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndStartDate() {
        mockPriceRetrieverResponseForPrices();

        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null);

        assertNotNull(prices);
        assertThat(prices.size(), is(2));
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndNoDates() {
        mockPriceRetrieverResponseForPrices();

        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);

        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndEndDate() {
        mockPriceRetrieverResponseForPrices();

        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, END_DATE);


        assertNotNull(prices);
        assertThat(prices.size(), is(2));
    }

    @Test
    public void shouldGetPriceNotFoundForUnavailablePriceByProductId() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(null);

        try {
            priceService.getPrice(PRODUCT_ID);
            fail("Expected an exception to be thrown as price does not exist");
        } catch (NoPriceFoundException e) {
            assertTrue(e.getMessage().equalsIgnoreCase("Price for product with id " + PRODUCT_ID + " was not found."));
        }
    }

    @Test(expected = NoPriceFoundException.class)
    public void shouldGetPriceNotFoundForUnavailablePriceByProductIdAndPriceHierarchy() {
        mockPriceRetrieverResponseForNoPrice();
        priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);
    }

    @Test
    public void shouldGetTrueForValidWholeSalePriceListInWhiteList() {
        assertTrue(priceService.isValidNodeId(Constant.whiteListPriceLists[0], PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    public void shouldGetFalseForWholeSalePriceListNotInWhiteList() {
        assertFalse(priceService.isValidNodeId(OUTLET_NODE_ID, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    public void shouldGetFalseForInValidWholeSalePriceList() {
        assertFalse(priceService.isValidNodeId(STORE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    public void shouldGetFalseForNullNodeIdForWholeSalePriceList() {
        assertFalse(priceService.isValidNodeId(null, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    public void shouldGetTrueForValidRetailPriceSapSiteCode() {
        when(priceRetriever.getMappedGln(Constant.STORE_ID_DEFAULT)).thenReturn(Constant.GLN);
        assertTrue(priceService.isValidNodeId(Constant.STORE_ID_DEFAULT, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    public void shouldGetTrueForValidRetailPriceGln() {
        when(priceRetriever.getMappedSiteCode(Constant.GLN)).thenReturn(Constant.SAP_SITE_CODE);
        assertTrue(priceService.isValidNodeId(Constant.GLN, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    public void shouldGetFalseForInvalidRetailPriceStoreId() {
        assertFalse(priceService.isValidNodeId(Constant.PRICELIST_ID_DEFAULT, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    public void shouldGetFalseFoNullRetailPriceStoreId() {
        assertFalse(priceService.isValidNodeId(null, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    public void shouldGetTrueForValidRetailPriceList() {
        assertTrue(priceService.isValidNodeId(Constant.PRICELIST_ID_DEFAULT, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Test
    public void shouldGetFalseForRetailPriceListInBlackList() {
        assertFalse(priceService.isValidNodeId(Constant.whiteListPriceLists[0], PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Test
    public void shouldGetFalseForInValidRetailPriceList() {
        assertFalse(priceService.isValidNodeId(STORE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Test
    public void shouldGetFalseForNullNodeIdForRetailPriceList() {
        assertFalse(priceService.isValidNodeId(null, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Ignore //to be done in pricehelper
    public void shouldGetPriceNotFoundForUnavailablePrice() {

        when(priceRepository.findByProductIdAndPriceHierarchyAndStartDateAndEndDate(PRODUCT_ID, OUTLET_NODE_ID, START_DATE, END_DATE)).thenReturn(null);
        when(pricehelper.getPriceListPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(null);

        try {
            priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);
            fail("Expected an exception to be thrown as price does not exist");
        } catch (NoPriceFoundException e) {
            assertTrue(e.getMessage().equalsIgnoreCase("Price for product with id " + PRODUCT_ID + " was not found."));
        }
    }

    private void mockPriceRetrieverFactory() {
        when(priceRetrieverFactory.getPriceRetriever(any(), anyBoolean())).thenReturn(priceRetriever);
    }

    private void mockPriceRetrieverResponseForPrice() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);
    }

    private void mockPriceRetrieverResponseForPrices() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getPrices(productsIds, OUTLET_NODE_ID)).thenReturn(Arrays.asList(PRICE_1, PRICE_2));
    }

    private void mockCurrentPriceRetrieverResponseForPrices() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getPrices(Arrays.asList(PRODUCT_ID), OUTLET_NODE_ID)).thenReturn(Arrays.asList(PRICE_1, PRICE_2));
    }

    private void mockPriceRetrieverResponseForNoPrice() {
        mockPriceRetrieverFactory();
        when(priceRetriever.getPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(null);
    }

    @Test
    public void validateisRequestForMinPrice() {
        when(priceConfig.getMinpricenodeid()).thenReturn(new ArrayList<String>(Arrays.asList("01", "02")));
        assertTrue(priceService.isRequestForMinPrice("01", PriceEnums.Level.PRICELIST));
        assertFalse(priceService.isRequestForMinPrice("05", PriceEnums.Level.PRICELIST));
        assertFalse(priceService.isRequestForMinPrice("02", PriceEnums.Level.ORGANISATION));
        assertFalse(priceService.isRequestForMinPrice("02", PriceEnums.Level.STORE));

    }

}

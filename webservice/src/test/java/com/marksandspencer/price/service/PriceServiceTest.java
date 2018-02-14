package com.marksandspencer.price.service;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.configuration.PriceHistoryConfig;
import com.marksandspencer.price.configuration.SecurityConfig;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertTrue;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.isOneOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static com.marksandspencer.price.utility.Constants.JSON_PRICE;
import static com.marksandspencer.price.utility.Constants.JSON_PRICES;
import static com.marksandspencer.price.utility.Constants.ACTUAL_JSON_PRICES;
import static com.marksandspencer.price.utility.Constants.ACTUAL_JSON_PRICE;



public class PriceServiceTest {

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private final List<String> productsIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String CURRENCY = "Euro";

	private static final String CURRENCY2 = "GBP";

	private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    private static Price PRICE_1;

    private static Price PRICE_2;

	private static Price PRICE_MULTIPLE_CURRENCIES;

    private static Price STORE_PRICE;

	private static Price STORE_PRICE_MULTIPLE_CURRENCIES;

    private static LocalDate START_DATE;

    private static LocalDate END_DATE;

    private final PriceRepository priceRepository = mock(PriceRepository.class);

    private final PriceHistoryConfig priceHistoryConfig = mock(PriceHistoryConfig.class);

    private final SecurityConfig securityConfig = mock(SecurityConfig.class);

    private final RestTemplate mockRestTemplate = mock(RestTemplate.class);

    private final PriceHelper pricehelper = mock(PriceHelper.class);

    private final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository, priceHistoryConfig, securityConfig, mockRestTemplate, pricehelper);

    private static final String OUTLET_NODE_ID = "05";

    private static final String STORE_NODE_ID = "0000012345";


    @Before
    public void setup() {
        PRICE_1 = PriceFactory.getPrice();
        PRICE_2 = PriceFactory.getPrice(PRODUCT_ID_2);
		PRICE_MULTIPLE_CURRENCIES = PriceFactory.getPriceWithMultipleCurrencies();
        STORE_PRICE = PriceFactory.getStorePrice(PRODUCT_ID, PriceEnums.Level.STORE, STORE_NODE_ID);
		STORE_PRICE_MULTIPLE_CURRENCIES = PriceFactory.getStorePriceWithMultipleCurrencies(PRODUCT_ID, PriceEnums.Level.STORE, STORE_NODE_ID);
        START_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidFrom();
        END_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidTo();
    }

    @Test
    public void shouldGetPriceListing() {
        final Page<Price> pagePrice = new PageImpl<>(Collections.singletonList(PRICE_1));
        when(priceRepository.findAll(defaultPageRequest)).thenReturn(pagePrice);

        final Page<PriceListing> listing = priceService.getPricesListings(defaultPageRequest);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
    }

    @Test
    public void shouldGetPriceByProductId() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(PRICE_1);
        final Price price = priceService.getPrice(PRODUCT_ID);

        assertNotNull(price);
        assertThat(price.getProductId(), is(PRODUCT_ID));
		final PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceInfoList().get(0);

		assertThat(priceInfo.getPriceByCurrency().get(0).getCurrency(), is(CURRENCY));
		assertThat(priceInfo.getValidFrom(), isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(0).getValidFrom(), PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidFrom()));
		assertThat(priceInfo.getValidTo(), isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(0).getValidTo(), PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidTo()));
		assertThat(priceInfo.getPriceByCurrency().get(0).getAmount(),
                isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(0).getPriceByCurrency().get(0).getAmount(), PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getPriceByCurrency().get(0).getAmount()));
    }

	@Test
	public void shouldGetPriceByProductIdWithMultipleCurrencies() {
		when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(PRICE_MULTIPLE_CURRENCIES);
		final Price price = priceService.getPrice(PRODUCT_ID);

		assertNotNull(price);
		assertThat(price.getProductId(), is(PRODUCT_ID));
		final PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceInfoList().get(0);
		assertThat(priceInfo.getPriceByCurrency().get(0).getCurrency(), is(CURRENCY2));
		assertThat(priceInfo.getPriceByCurrency().get(1).getCurrency(), is(CURRENCY));

		assertThat(priceInfo.getValidFrom(), isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(0).getValidFrom(), PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidFrom()));
		assertThat(priceInfo.getValidTo(), isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(0).getValidTo(), PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidTo()));
		assertThat(priceInfo.getPriceByCurrency().get(0).getAmount(),
				isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(0).getPriceByCurrency().get(0).getAmount(), PRICE_1.getPriceHierarchies().get(0).getPriceInfoList().get(1).getPriceByCurrency().get(0).getAmount()));
	}

    @Test
    public void shouldGetPriceByProductIdAndExactStartDateAndExactEndDatePriceHierarchy() {
        when(priceRepository.findByProductIdAndNodeId(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);
        when(pricehelper.getPriceListPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);
        final List<PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceInfoList();

        // need to expect certain number of price lists
        assertTrue("Test is not good enough since not filtering multiple lists", ORIG_PRICE.size() > 1);

        final Price price = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);

		final PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceInfoList().get(0);

		assertNotNull(price);
		assertThat(price.getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.PRICELIST));
		assertThat(price.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
		assertNotEquals("Filtering the list so expect a different number of prices than original product", ORIG_PRICE.size(), price.getPriceHierarchies().get(0).getPriceInfoList().size());
		assertEquals("We know how many price lists we are expecting", 1, price.getPriceHierarchies().get(0).getPriceInfoList().size());
		assertThat(priceInfo.getPriceByCurrency().get(0).getAmount(), is(ORIG_PRICE.get(1).getPriceByCurrency().get(0).getAmount()));
		assertThat(priceInfo.getValidFrom(), is(ORIG_PRICE.get(1).getValidFrom()));
		assertThat(priceInfo.getValidTo(), is(ORIG_PRICE.get(1).getValidTo()));
    }

    @Test
    public void shouldGetAllPriceListByProductIdAndEarlierStartDateAndLaterEndDatePriceHierarchy() {
        LocalDate earlierStartDate = LocalDate.parse("2017-04-18");
        LocalDate laterEndDate = LocalDate.parse("2021-05-08");
        when(priceRepository.findByProductIdAndNodeId(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);

        final List<PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceInfoList();

        when(pricehelper.getPriceListPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);

        System.out.println(ORIG_PRICE);
        // need to expect certain number of price lists
        assertTrue("Test is not good enough since not filtering multiple lists", ORIG_PRICE.size() > 1);

        final Price price = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, earlierStartDate, laterEndDate);

		final PriceInfo priceInfo = price.getPriceHierarchies().get(0).getPriceInfoList().get(0);

		assertNotNull(price);
		assertThat(price.getPriceHierarchies().get(0).getLevel(), is(PriceEnums.Level.PRICELIST));
		assertThat(price.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
		assertEquals("Not filtering the list so expect the same number of prices to the original product", ORIG_PRICE.size(), price.getPriceHierarchies().get(0).getPriceInfoList().size());
		assertEquals("We know how many price lists we are expecting", 2, price.getPriceHierarchies().get(0).getPriceInfoList().size());
		assertThat(priceInfo.getPriceByCurrency().get(0).getAmount(), is(ORIG_PRICE.get(0).getPriceByCurrency().get(0).getAmount()));
		assertThat(priceInfo.getValidFrom(), is(ORIG_PRICE.get(0).getValidFrom()));
		assertThat(priceInfo.getValidTo(), is(ORIG_PRICE.get(0).getValidTo()));
		assertThat(price.getPriceHierarchies().get(0).getPriceInfoList().get(1).getPriceByCurrency().get(0).getAmount(), is(ORIG_PRICE.get(1).getPriceByCurrency().get(0).getAmount()));
		assertThat(price.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidFrom(), is(ORIG_PRICE.get(1).getValidFrom()));
		assertThat(price.getPriceHierarchies().get(0).getPriceInfoList().get(1).getValidTo(), is(ORIG_PRICE.get(1).getValidTo()));
	}

    @Test
    public void shouldGetCurrentPriceByProductIdAndPriceHierarchyAndNoDates() {
        when(priceRepository.findByProductIdAndNodeId(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);

        when(pricehelper.getPriceListPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);
        final Price price = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);

        assertNotNull(price);
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndStartdateAndEndDateAndPriceHierarchy() {
        when(pricehelper.filterPriceByNodeId(PRICE_1, OUTLET_NODE_ID)).thenReturn(PRICE_1);
        when(pricehelper.filterPriceByNodeId(PRICE_2, OUTLET_NODE_ID)).thenReturn(PRICE_2);

        when(priceRepository.findByProductIdInAndNodeId(productsIds, OUTLET_NODE_ID)).thenReturn(Arrays.asList(PRICE_1, PRICE_2));

        final List<Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);

        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetPriceHistory() {
        SecurityConfig localsecurityConfig = new SecurityConfig();
        SecurityConfig.User user = localsecurityConfig.new User();
        user.setName("user");
        user.setPassword("pass");
        LocalDate startDate = LocalDate.parse("2017-04-18");
        LocalDate endDate = LocalDate.now().minusMonths(4);
        when(securityConfig.getUser()).thenReturn(user);
        when(priceHistoryConfig.getEndpoint()).thenReturn(URI.create("http://localhost"));
        when(mockRestTemplate.exchange(Mockito.anyString(), Mockito.<HttpMethod>any(), Mockito.<HttpEntity<?>>any(), Mockito.<Class<String>>any())).thenReturn(new ResponseEntity<>(ACTUAL_JSON_PRICE, HttpStatus.OK));

        String price = priceService.getPriceHistory(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, startDate, endDate);

        assertNotNull(price);
        assertThat(price, is(JSON_PRICE));
    }

    @Test
    public void shouldGetPriceHistories() {
        ProductIds prodIds = new ProductIds();
        prodIds.setProductIds(productsIds);
        SecurityConfig localsecurityConfig = new SecurityConfig();
        SecurityConfig.User user = localsecurityConfig.new User();
        user.setName("user");
        user.setPassword("pass");
        LocalDate startDate = LocalDate.parse("2017-04-18");
        LocalDate endDate = LocalDate.now().minusMonths(4);
        when(securityConfig.getUser()).thenReturn(user);
        when(priceHistoryConfig.getEndpoint()).thenReturn(URI.create("http://localhost"));

        when(mockRestTemplate.exchange(Mockito.anyString(), Mockito.<HttpMethod>any(), Mockito.<HttpEntity<?>>any(), Mockito.<Class<String>>any())).thenReturn(new ResponseEntity<>(ACTUAL_JSON_PRICES, HttpStatus.OK));

        String prices = priceService.getPriceHistories(prodIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, startDate, endDate);

        assertNotNull(prices);
        assertThat(prices, is(JSON_PRICES));
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndNoDates() {
        when(priceRepository.findByProductIdInAndNodeId(productsIds, OUTLET_NODE_ID)).thenReturn(Arrays.asList(PRICE_1, PRICE_2));

        final List<Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);

        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndStartDate() {
        when(priceRepository.findByProductIdInAndNodeId(productsIds, OUTLET_NODE_ID)).thenReturn(Arrays.asList(PRICE_1, PRICE_2));

        final List<Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null);

        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndEndDate() {
        when(priceRepository.findByProductIdInAndNodeId(productsIds, OUTLET_NODE_ID)).thenReturn(Arrays.asList(PRICE_1, PRICE_2));

        final List<Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, END_DATE);

        assertNotNull(prices);
        assertThat(prices.size() , is(2));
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

    @Test
    public void shouldGetCurrentStorePriceByProductIdAndNodeIdAndNoDates() {
        when(priceRepository.findByProductIdAndNodeId(PRODUCT_ID, STORE_NODE_ID)).thenReturn(STORE_PRICE);
        when(pricehelper.getSapSiteCode(STORE_NODE_ID)).thenReturn(STORE_NODE_ID);
        when(pricehelper.filterPriceByNodeId(STORE_PRICE, STORE_NODE_ID)).thenReturn(STORE_PRICE);

        final Price actualPrice = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, STORE_NODE_ID, null, null);

        assertPriceDetails(STORE_PRICE, actualPrice);
    }

    @Test
    public void shouldGetCurrentStorePriceByProductIdAndNodeIdAndStartDateAndEndDate() {
        when(priceRepository.findByProductIdAndNodeId(PRODUCT_ID, STORE_NODE_ID)).thenReturn(STORE_PRICE);
        when(pricehelper.getSapSiteCode(STORE_NODE_ID)).thenReturn(STORE_NODE_ID);
        when(pricehelper.filterPriceByNodeId(STORE_PRICE, STORE_NODE_ID)).thenReturn(STORE_PRICE);

        final Price actualPrice = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, STORE_NODE_ID, START_DATE, END_DATE);

        assertPriceDetails(STORE_PRICE, actualPrice);
    }

    @Test
    public void shouldGetCurrentPriceListIfStorePriceNotPresent() {
        when(pricehelper.getSapSiteCode(STORE_NODE_ID)).thenReturn(STORE_NODE_ID);
        when(priceRepository.findByProductIdAndNodeId(PRODUCT_ID, STORE_NODE_ID)).thenReturn(null);
        when(pricehelper.getPriceListId(STORE_NODE_ID)).thenReturn(OUTLET_NODE_ID);
        when(pricehelper.getPriceListPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);
        when(pricehelper.filterPriceByNodeId(PRICE_1, OUTLET_NODE_ID)).thenReturn(PRICE_1);

        final Price actualPrice = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.STORE, STORE_NODE_ID, null, null);

        assertPriceDetails(PRICE_1, actualPrice);
    }

    @Test
    public void shouldGetCurrentStorePriceByProductIdsAndNodeIdAndNoDates() {
        when(pricehelper.getSapSiteCode(STORE_NODE_ID)).thenReturn(STORE_NODE_ID);
        when(priceRepository.findByProductIdInAndNodeId(productsIds, STORE_NODE_ID)).thenReturn(Arrays.asList(PRICE_1, PRICE_2));

        final List<Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.STORE, STORE_NODE_ID, null, null);
        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetCurrentStorePriceByProductIdsAndPriceListPriceByProducrIdsNotHavingStorePriceAndNodeIdAndNoDates() {
        List<Price> storePrice = Arrays.asList(STORE_PRICE);
        List<Price> priceListPrice = Arrays.asList(PRICE_1);

        when(pricehelper.getSapSiteCode(STORE_NODE_ID)).thenReturn(STORE_NODE_ID);
        when(priceRepository.findByProductIdInAndNodeId(productsIds, STORE_NODE_ID)).thenReturn(storePrice);
        when(pricehelper.filterPriceByNodeId(STORE_PRICE, STORE_NODE_ID)).thenReturn(STORE_PRICE);
        when(pricehelper.getPriceListPriceForProductsNotHavingStorePrice(storePrice, productsIds, STORE_NODE_ID)).thenReturn(priceListPrice);

        final List<Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.STORE, STORE_NODE_ID, null, null);
        assertNotNull(prices);
        assertThat(prices.size() , is(2));
    }

    @Test
    public void shouldGetCurrentStorePriceByProductIdsAndPriceListPriceByProductIdsNotHavingStorePriceAndNodeIdAndDates() {
        List<Price> storePrice = Arrays.asList(STORE_PRICE);
        List<Price> priceListPrice = Arrays.asList(PRICE_1);

        when(pricehelper.getSapSiteCode(STORE_NODE_ID)).thenReturn(STORE_NODE_ID);
        when(priceRepository.findByProductIdInAndNodeId(productsIds, STORE_NODE_ID)).thenReturn(storePrice);
        when(pricehelper.filterPriceByNodeId(STORE_PRICE, STORE_NODE_ID)).thenReturn(STORE_PRICE);
        when(pricehelper.getPriceListPriceForProductsNotHavingStorePrice(storePrice, productsIds, STORE_NODE_ID)).thenReturn(priceListPrice);

        final List<Price> actualPrice = priceService.getPrices(productsIds, PriceEnums.Level.STORE, STORE_NODE_ID, START_DATE, END_DATE);
        assertNotNull(actualPrice);
        assertThat(actualPrice.size() , is(2));

        assertPriceDetails(STORE_PRICE, actualPrice.get(0));
        assertPriceDetails(PRICE_1, actualPrice.get(1));


    }

    private void assertPriceDetails(Price expectedPrice, Price actualPrice) {
        final List<PriceInfo> expectedPriceInfoList = expectedPrice.getPriceHierarchies().get(0).getPriceInfoList();
        final List<PriceInfo> actualPriceInfoList = actualPrice.getPriceHierarchies().get(0).getPriceInfoList();

        assertNotNull(actualPrice);
        assertThat(actualPrice.getPriceHierarchies().get(0).getLevel(), is(expectedPrice.getPriceHierarchies().get(0).getLevel()));
        assertThat(actualPrice.getPriceHierarchies().get(0).getNodeId(), is(expectedPrice.getPriceHierarchies().get(0).getNodeId()));

        assertEquals(expectedPriceInfoList.size(), actualPrice.getPriceHierarchies().get(0).getPriceInfoList().size());

		for (int i = 0; i < expectedPriceInfoList.size(); i++) {
			assertThat(actualPriceInfoList.get(i).getPriceByCurrency().get(0).getAmount(), is(expectedPriceInfoList.get(i).getPriceByCurrency().get(0).getAmount()));
			assertThat(actualPriceInfoList.get(i).getValidFrom(), is(expectedPriceInfoList.get(i).getValidFrom()));
			assertThat(actualPriceInfoList.get(i).getValidTo(), is(expectedPriceInfoList.get(i).getValidTo()));
		}

    }

}

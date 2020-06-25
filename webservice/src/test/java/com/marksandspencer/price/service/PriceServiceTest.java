package com.marksandspencer.price.service;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.PriceRepositoryImpl;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import com.marksandspencer.price.utility.DateUtility;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static junit.framework.TestCase.assertTrue;
import static junit.framework.TestCase.fail;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.isOneOf;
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
@DisplayName("Price Service Test")
public class PriceServiceTest {

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private static final String PRODUCT_ID_3 = "1211";

    private final List<String> productsIds = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String CURRENCY = "EUR";

    private static final String CURRENCY2 = "GBP";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PageRequest defaultPageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);

    private static RetailPrice PRICE_1;

    private static RetailPrice PRICE_2;

    private static RetailPrice PRICE_3;

    private static RetailPrice PRICE_MULTIPLE_CURRENCIES;

    private static RetailPrice PRICE_MULTIPLE_UNIT_OF_PRICES;

    private static RetailPrice ORGANISATION_PRICE;

    private static RetailPrice STORE_PRICE_MULTIPLE_CURRENCIES;

    private static LocalDate START_DATE;

    private static LocalDate END_DATE;

    private static int MAXIMUM_DAYS_FOR_EFFECTIVE_FROM = 14;

    private PriceRetriever priceRetriever = mock(PriceRetriever.class);

    private PriceRepository priceRepository = mock(PriceRepository.class);

    private final PriceRepositoryImpl priceRepositoryImpl = mock(PriceRepositoryImpl.class);

    private final PriceHelper pricehelper = mock(PriceHelper.class);

    private final PriceRetrieverFactory priceRetrieverFactory = mock(PriceRetrieverFactory.class);

    private final PriceListFilterByDateRepository priceListFilterByDate = mock(PriceListFilterByDateRepository.class);

    private PriceConfig priceConfig = mock(com.marksandspencer.price.configuration.PriceConfig.class);

    private final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository, pricehelper, priceRetrieverFactory, priceConfig, priceRepositoryImpl);

    private static final PageImpl<PriceListingByStartDate> priceList = PriceFactory.getPriceListByValidFromDate();

    PageImpl<RetailPrice> priceListByLastUpdatedDate = PriceFactory.getPriceListByLastUpdatedDate();

    private static final String OUTLET_NODE_ID = "05";

    private static final String STORE_NODE_ID = "0000012345";

    private static final LocalDate VALID_FROM_DATE = LocalDate.parse("2016-08-07");

    private static final LocalDate VALID_TO_DATE = LocalDate.parse("2017-08-07");

    private static final String LAST_UPDATED_START_DATE = "2017-08-07";

    private static final String LAST_UPDATED_TO_DATE = "2017-11-10";

    private static final LocalDate DATE_JAN_1 = LocalDate.parse("2018-01-01");

    private static final LocalDate DATE_JAN_15 = LocalDate.parse("2018-01-15");

    private static final LocalDate DATE_JAN_16 = LocalDate.parse("2018-01-16");

    @BeforeEach
    public void setup() {
        PRICE_1 = PriceFactory.getPrice();
        PRICE_2 = PriceFactory.getPrice(PRODUCT_ID_2);
        PRICE_3 = PriceFactory.getPrice();
        ORGANISATION_PRICE = PriceFactory.getOrganisationPrice(PRODUCT_ID_3);
        PRICE_MULTIPLE_CURRENCIES = PriceFactory.getPriceWithMultipleCurrencies();
        PRICE_MULTIPLE_UNIT_OF_PRICES = PriceFactory.getPriceWithMultipleUnitOfPrices();
        STORE_PRICE_MULTIPLE_CURRENCIES = PriceFactory.getStorePriceWithMultipleCurrencies(PRODUCT_ID, PriceEnums.Level.STORE, STORE_NODE_ID);
        START_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom();
        END_DATE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo();
        when(priceRetrieverFactory.getPriceRetriever(any(PriceEnums.Level.class), anyBoolean())).thenReturn(priceRetriever);
    }

    @Test
    @DisplayName("Should Get Price By Product Id")
    public void shouldGetPriceByProductId() {
        when(priceRepository.findByProductId(PRODUCT_ID)).thenReturn(PRICE_1);
        final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID);
        assertNotNull(price);
        assertThat(price.getProductId(), is(PRODUCT_ID));
        final com.marksandspencer.price.domain.mapper.objects.PriceByCurrency priceByCurrency = price.getPriceHierarchies().get(0).getPriceByCurrency().get(0);
        final com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = priceByCurrency.getPriceInfoList().get(0);
        assertThat(priceByCurrency.getCurrency(), is(CURRENCY));
        assertThat(priceInfo.getValidFrom(),
                isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidFrom(),
                        PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidFrom()));
        assertThat(priceInfo.getValidTo(),
                isOneOf(PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getValidTo(),
                        PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getValidTo()));
        String amount1 = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getAmount();
        String amount2 = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).getAmount();
        assertThat(priceInfo.getAmount(), isOneOf(amount1, amount2));
    }

    @Test
    @DisplayName("Should Get Price By Product Id With Multiple Unit Of Prices")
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
        assertThat(priceInfo.getAmount(), is(PRICE_MULTIPLE_UNIT_OF_PRICES.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(0).getAmount()));
    }

    @Test
    @DisplayName("Should Get Price By Product Id With Multiple Currencies")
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
        assertThat(priceInfo.getAmount(), isOneOf(amount1, amount2));
    }

    @Test
    @DisplayName("Should Get Price By Product Id And Exact Start Date And Exact End Date Price Hierarchy")
    public void shouldGetPriceByProductIdAndExactStartDateAndExactEndDatePriceHierarchy() {
        mockPriceRetrieverResponseForPrice();
        final List<PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();
        // need to expect certain number of price lists
        Assertions.assertTrue(ORIG_PRICE.size() > 1, "Test is not good enough since not filtering multiple lists");
        final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);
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
        final List<PriceInfo> ORIG_PRICE = PRICE_1.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();
        // need to expect certain number of price lists
        Assertions.assertTrue(ORIG_PRICE.size() > 1, "Test is not good enough since not filtering multiple lists");
        final com.marksandspencer.price.domain.mapper.objects.Price price = priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, earlierStartDate, laterEndDate);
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
    @DisplayName("Should Get Prices By Product Ids And Pricehierarchy And No Dates")
    public void shouldGetPricesByProductIdsAndPricehierarchyAndNoDates() {
        mockPriceRetrieverResponseForPrices();
        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);
        assertNotNull(prices);
        assertThat(prices.size(), is(2));
    }

    @Test
    @DisplayName("Should Get Prices By Product Ids Id And Startdate And End Date And Price Hierarchy")
    public void shouldGetPricesByProductIdsIdAndStartdateAndEndDateAndPriceHierarchy() {
        mockPriceRetrieverResponseForPrices();
        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, END_DATE);
        assertNotNull(prices);
        assertThat(prices.size(), is(2));
    }

    @Test
    @DisplayName("Should Get Current Price")
    public void shouldGetCurrentPrice() {
        mockPriceRetrieverResponseForPrice();
        final com.marksandspencer.price.domain.mapper.objects.current.Price price = priceService.getCurrentPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, START_DATE);
        assertNotNull(price);
    }

    @Test
    @DisplayName("Should Get Prices By Product Ids Id And Pricehierarchy And Start Date")
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndStartDate() {
        mockPriceRetrieverResponseForPrices();
        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, START_DATE, null);
        assertNotNull(prices);
        assertThat(prices.size(), is(2));
    }

    @Test
    @DisplayName("Should Get Prices By Product Ids Id And Pricehierarchy And No Dates")
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndNoDates() {
        mockPriceRetrieverResponseForPrices();
        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);
        assertNotNull(prices);
        assertThat(prices.size(), is(2));
    }

    @Test
    @DisplayName("Should Get Prices By Product Ids Id And Pricehierarchy And End Date")
    public void shouldGetPricesByProductIdsIdAndPricehierarchyAndEndDate() {
        mockPriceRetrieverResponseForPrices();
        final List<com.marksandspencer.price.domain.mapper.objects.Price> prices = priceService.getPrices(productsIds, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, END_DATE);
        assertNotNull(prices);
        assertThat(prices.size(), is(2));
    }

    @Test
    @DisplayName("Should Get Price Not Found For Unavailable Price By Product Id")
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
    @DisplayName("Should Get Price Not Found For Unavailable Price By Product Id And Price Hierarchy")
    public void shouldGetPriceNotFoundForUnavailablePriceByProductIdAndPriceHierarchy() {
        assertThrows(NoPriceFoundException.class, () -> {
            mockPriceRetrieverResponseForNoPrice();
            priceService.getPrice(PRODUCT_ID, PriceEnums.Level.PRICELIST, OUTLET_NODE_ID, null, null);
        });
    }

    @Disabled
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

    // junit for new end point - price listing by validfrom date
    @Test
    @DisplayName("Validate Get Prices By Start Date Test")
    public void validateGetPricesByStartDateTest() {
        PageRequest pageRequest = PageRequest.of(1, 7, null);
        LocalDate startDate = LocalDate.now();
        when(priceRetrieverFactory.getPriceRetriever(any(), anyBoolean())).thenReturn(priceRetriever);
        when(priceRetriever.getPricesByStartDate("21", VALID_FROM_DATE, VALID_TO_DATE, pageRequest)).thenReturn(priceList);
        final Page<PriceListingByStartDate> listingResponse = priceService.getPricesByStartDate(PriceEnums.Level.PRICELIST, "21", VALID_FROM_DATE, VALID_TO_DATE, pageRequest);
        assertThat(listingResponse.getTotalElements(), is(2L));
    }

    @Test
    @DisplayName("Should Return Small Date Range As Valid")
    public void shouldReturnSmallDateRangeAsValid() {
        when(priceConfig.getMaximumDaysForEffectiveFrom()).thenReturn(MAXIMUM_DAYS_FOR_EFFECTIVE_FROM);
        assertThat(priceService.isValidStartDateRange(DATE_JAN_1, DATE_JAN_15), is(true));
    }

    @Test
    @DisplayName("Should Return Single Day Date Range As Valid")
    public void shouldReturnSingleDayDateRangeAsValid() {
        when(priceConfig.getMaximumDaysForEffectiveFrom()).thenReturn(MAXIMUM_DAYS_FOR_EFFECTIVE_FROM);
        assertThat(priceService.isValidStartDateRange(DATE_JAN_1, DATE_JAN_1), is(true));
    }

    @Test
    @DisplayName("Should Return Start Date After End Date Date Range As Invalid")
    public void shouldReturnStartDateAfterEndDateDateRangeAsInvalid() {
        when(priceConfig.getMaximumDaysForEffectiveFrom()).thenReturn(MAXIMUM_DAYS_FOR_EFFECTIVE_FROM);
        assertThat(priceService.isValidStartDateRange(DATE_JAN_16, DATE_JAN_15), is(false));
    }

    @Test
    @DisplayName("Should Return Large Date Range As Invalid")
    public void shouldReturnLargeDateRangeAsInvalid() {
        when(priceConfig.getMaximumDaysForEffectiveFrom()).thenReturn(MAXIMUM_DAYS_FOR_EFFECTIVE_FROM);
        assertThat(priceService.isValidStartDateRange(DATE_JAN_1, DATE_JAN_16), is(false));
    }

    // junit for new end point - price listing by lastupdated date
    @Test
    @DisplayName("Should Get Prices By Last Updated Date")
    public void shouldGetPricesByLastUpdatedDate() {
        PageRequest pageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE, null);
        final Optional<Instant> updatedFrom = Optional.ofNullable(DateUtility.getInstantFromParsedDate(LAST_UPDATED_START_DATE));
        final Optional<Instant> updatedTo = Optional.ofNullable(DateUtility.getInstantFromParsedDate(LAST_UPDATED_TO_DATE));
        when(priceRepositoryImpl.listPricesByLastUpdatedSource(updatedFrom, updatedTo, pageRequest)).thenReturn(priceListByLastUpdatedDate);
        Page<RetailPrice> priceListing = priceRepositoryImpl.listPricesByLastUpdatedSource(updatedFrom, updatedTo, pageRequest);
        assertThat(priceListing.getTotalElements(), is(2L));
    }

    @Test
    @DisplayName("Should Not Get Current Price If No Price Info")
    public void shouldNotGetCurrentPriceIfNoPriceInfo() {
        assertThrows(NoPriceFoundException.class, () -> {
            LocalDate today = LocalDate.now().minus(1, ChronoUnit.MONTHS);
            PriceInfo[] priceInfo = {};
            PRICE_3.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).setPriceInfoList(Arrays.asList(priceInfo));
            when(priceRetriever.getPrice(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_3);
            priceService.getCurrentPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, today);
        });
    }

    @Test
    @Disabled
    @DisplayName("Should Get No Price Found Exception When No Price Found")
    public void shouldGetNoPriceFoundExceptionWhenNoPriceFound() {
        assertThrows(NoPriceFoundException.class, () -> {
            mockPriceRetrieverResponseForNoPrice();
            priceService.getCurrentPrice(PRODUCT_ID, PriceEnums.Level.STORE, OUTLET_NODE_ID, START_DATE);
        });
    }
}

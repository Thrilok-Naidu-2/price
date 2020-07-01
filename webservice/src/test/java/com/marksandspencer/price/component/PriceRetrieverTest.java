package com.marksandspencer.price.component;

import com.marksandspencer.price.component.retriever.OrganisationPriceRetriever;
import com.marksandspencer.price.component.retriever.PriceListPriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.component.retriever.StorePriceRetriever;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@DisplayName("Price Retriever Test")
public class PriceRetrieverTest {

    @Mock
    private PriceRepository repository;

    @Mock
    private WholesalePriceRepository wholesalePriceRepository;

    @Mock
    private PriceHelper priceHelper;

    @Mock
    private PriceRetrieverFactory priceRetrieverFactory;

    private OrganisationPriceRetriever organisationPriceRetriever;

    private PriceListPriceRetriever priceListPriceRetriever;

    private PriceListPriceRetriever priceListPriceRetrieverGetParentHierarchy;

    @Mock
    private PriceListFilterByDateRepository priceListFilterByDateRepository;

    private StorePriceRetriever storePriceRetrieverGetParentHierarchy;

    private StorePriceRetriever storePriceRetriever;

    private static final String PRODUCT_ID = "123456";

    private static final String PRODUCTID_WHOLESALE = "123400";

    private static final String PRODUCT_ID_2 = "234567";

    private static final String PRODUCT_ID_3 = "345678";

    private static final String PRODUCT_ID_4 = "456789";

    private static final Price PRICE_ORGANISATION = PriceFactory.getOrganisationPrice(PRODUCT_ID);

    private static final String NODE_ID_ORGANISATION = "1000";

    private static final Price PRICE_PRICELIST = PriceFactory.getPrice(PRODUCT_ID);

    private static final String NODE_ID_PRICELIST = "05";

    private static final Price PRICE_STORE = PriceFactory.getStorePrice(PRODUCT_ID);

    private static final WholesalePrice WHOLESALE_PRICE_PRICELIST = PriceFactory.getWholesalePrice(PRODUCT_ID);

    private static final String NODE_ID_STORE = "1234";

    private static final String GLN = "1234567896321";

    private static final PageImpl<PriceListingByStartDate> priceList = PriceFactory.getPriceListByValidFromDate();

    private static final LocalDate VALIDFROMDATE = LocalDate.parse("2016-08-07");

    private static final LocalDate VALIDTODATE = LocalDate.parse("2017-08-07");

    private static final String NODEID = "21";

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
        organisationPriceRetriever = new OrganisationPriceRetriever(repository, wholesalePriceRepository, priceHelper, priceRetrieverFactory, false, priceListFilterByDateRepository);
        priceListPriceRetriever = new PriceListPriceRetriever(repository, wholesalePriceRepository, priceHelper, priceRetrieverFactory, false, priceListFilterByDateRepository);
        storePriceRetriever = new StorePriceRetriever(repository, wholesalePriceRepository, priceHelper, priceRetrieverFactory, false, priceListFilterByDateRepository);
        storePriceRetrieverGetParentHierarchy = new StorePriceRetriever(repository, wholesalePriceRepository, priceHelper, priceRetrieverFactory, true, priceListFilterByDateRepository);
        priceListPriceRetrieverGetParentHierarchy = new PriceListPriceRetriever(repository, wholesalePriceRepository, priceHelper, priceRetrieverFactory, true, priceListFilterByDateRepository);
    }

    @Test
    @DisplayName("Should Get Current Price For Store At Price List Level When Not At Store Level")
    public void shouldGetCurrentPriceForStoreAtPriceListLevelWhenNotAtStoreLevel() {
        mockHierarchyTraversingToPriceList(PRODUCT_ID);
        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);
        assertThat(actual, is(PRICE_PRICELIST));
    }

    @Test
    @DisplayName("Should Get Current Price For Store At Organisation Level When Not At Store Level")
    public void shouldGetCurrentPriceForStoreAtOrganisationLevelWhenNotAtStoreLevel() {
        mockHierarchyTraversingToOrganisation(PRODUCT_ID);
        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);
        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    @DisplayName("Should Get Current Price For Store At Organisation Level When Not At Store Level When Sap Site Code")
    public void shouldGetCurrentPriceForStoreAtOrganisationLevelWhenNotAtStoreLevelWhenSapSiteCode() {
        mockHierarchyTraversingToOrganisation(PRODUCT_ID);
        when(priceHelper.getGln(NODE_ID_STORE)).thenReturn(GLN);
        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);
        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    @DisplayName("Should Get Current Price For Store At Price List Level When Not At Store Level When Sap Site Code")
    public void shouldGetCurrentPriceForStoreAtPriceListLevelWhenNotAtStoreLevelWhenSapSiteCode() {
        mockHierarchyTraversingToPriceList(PRODUCT_ID);
        when(priceHelper.getGln(NODE_ID_STORE)).thenReturn(GLN);
        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);
        assertThat(actual, is(PRICE_PRICELIST));
    }

    @Test
    @DisplayName("Should Not Get Current Price For Store At Any Level Due To Missing Price")
    public void shouldNotGetCurrentPriceForStoreAtAnyLevelDueToMissingPrice() {
        mockHierarchyTraversingToOrganisationWithNoData(PRODUCT_ID);
        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);
        assertNull(actual);
    }

    @Test
    @DisplayName("Should Get Organisation Price")
    public void shouldGetOrganisationPrice() {
        mockOrganisation(PRODUCT_ID);
        final Price actual = organisationPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_ORGANISATION);
        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    @DisplayName("Should Get Price List Price")
    public void shouldGetPriceListPrice() {
        mockPriceList(PRODUCT_ID);
        final Price actual = priceListPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);
        assertThat(actual, is(PRICE_PRICELIST));
    }

    @Test
    @DisplayName("Should Get Organisation Price When Price List Price Is Not Available")
    public void shouldGetOrganisationPriceWhenPriceListPriceIsNotAvailable() {
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);
        final Price actual = priceListPriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);
        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    @DisplayName("Should Not Get Available Higher Hierarchy Price Records When Price List Is Not Available")
    public void shouldNotGetAvailableHigherHierarchyPriceRecordsWhenPriceListIsNotAvailable() {
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);
        final Price actual = priceListPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);
        assertNull(actual);
    }

    @Test
    @DisplayName("Should Get Store Price")
    public void shouldGetStorePrice() {
        mockStore(PRODUCT_ID);
        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);
        assertThat(actual, is(PRICE_STORE));
    }

    @Test
    @DisplayName("Should Not Get Available Higher Hierarchy Price Records When Store Price Is Not Available")
    public void shouldNotGetAvailableHigherHierarchyPriceRecordsWhenStorePriceIsNotAvailable() {
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);
        mockStoreWithoutPrice(PRODUCT_ID);
        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);
        assertNull(actual);
    }

    @Test
    @DisplayName("Should Get No Price For Organisation Without Price")
    public void shouldGetNoPriceForOrganisationWithoutPrice() {
        mockOrganisationWithoutPrice(PRODUCT_ID);
        final Price actual = organisationPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_ORGANISATION);
        assertNull(actual);
    }

    @Test
    @DisplayName("Should Only Get Store Prices When More Available For Price Records")
    public void shouldOnlyGetStorePricesWhenMoreAvailableForPriceRecords() {
        mockPrices();
        final List<String> productIdList = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2, PRODUCT_ID_3, PRODUCT_ID_4);
        final List<RetailPrice> actual = storePriceRetriever.getPrices(productIdList, NODE_ID_STORE);
        assertThat(actual.size(), is(1));
    }

    private void mockPrice(final String productId, final String nodeId, final RetailPrice result) {
        when(priceHelper.getSapSiteCode(nodeId)).thenReturn(nodeId);
        when(repository.findByProductIdAndNodeId(productId, nodeId)).thenReturn(result);
        when(priceHelper.filterPriceByNodeId(result, nodeId)).thenReturn(result);
    }

    private void mockOrganisation(final String productId) {
        when(priceHelper.getOrganisationIdFromGln(any())).thenReturn(NODE_ID_ORGANISATION);
        when(priceHelper.getOrganisationIdFromPriceList(any())).thenReturn(NODE_ID_ORGANISATION);
        mockPrice(productId, NODE_ID_ORGANISATION, getOrganisationPrice(productId));
    }

    private void mockPrices() {
        final List<RetailPrice> storePrices = new ArrayList<>();
        storePrices.add(getStorePrice(PRODUCT_ID_3));
        when(repository.findByProductIdInAndNodeId(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2, PRODUCT_ID_3, PRODUCT_ID_4), NODE_ID_STORE)).thenReturn(storePrices);
        when(priceHelper.filterPricesByNodeId(storePrices, NODE_ID_STORE)).thenReturn(storePrices);
        final List<RetailPrice> priceListPrices = new ArrayList<>();
        priceListPrices.add(getPriceListPrice(PRODUCT_ID_2));
        when(repository.findByProductIdInAndNodeId(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2, PRODUCT_ID_4), NODE_ID_PRICELIST)).thenReturn(priceListPrices);
        when(priceHelper.filterPricesByNodeId(priceListPrices, NODE_ID_PRICELIST)).thenReturn(priceListPrices);
        mockPriceList(PRODUCT_ID_2);
        mockStoreWithoutPrice(PRODUCT_ID_2);
        final List<RetailPrice> organisationPrices = new ArrayList<>();
        organisationPrices.add(getOrganisationPrice(PRODUCT_ID));
        when(repository.findByProductIdInAndNodeId(Arrays.asList(PRODUCT_ID, PRODUCT_ID_4), NODE_ID_ORGANISATION)).thenReturn(organisationPrices);
        when(priceHelper.filterPricesByNodeId(organisationPrices, NODE_ID_ORGANISATION)).thenReturn(organisationPrices);
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);
        mockStoreWithoutPrice(PRODUCT_ID);
    }

    private void mockPriceList(final String productId) {
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        mockPrice(productId, NODE_ID_PRICELIST, getPriceListPrice(productId));
    }

    private void mockHierarchyTraversingToPriceList(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        mockPrice(productId, NODE_ID_PRICELIST, getPriceListPrice(productId));
    }

    private void mockHierarchyTraversingToOrganisation(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.PRICELIST)).thenReturn(organisationPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_ORGANISATION);
        mockPrice(productId, NODE_ID_ORGANISATION, getOrganisationPrice(productId));
    }

    private void mockHierarchyTraversingToOrganisationWithNoData(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.PRICELIST)).thenReturn(organisationPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_ORGANISATION);
        mockPrice(productId, NODE_ID_ORGANISATION, null);
    }

    private void mockStore(final String productId) {
        when(priceHelper.getGln(any())).thenReturn(NODE_ID_STORE);
        when(priceHelper.getSapSiteCode(any())).thenReturn(NODE_ID_STORE);
        mockPrice(productId, NODE_ID_STORE, getStorePrice(productId));
    }

    private void mockOrganisationWithoutPrice(final String productId) {
        when(priceHelper.getOrganisationIdFromGln(any())).thenReturn(NODE_ID_ORGANISATION);
        when(repository.findByProductIdAndNodeId(productId, NODE_ID_ORGANISATION)).thenReturn(null);
    }

    private void mockPriceListWithoutPrice(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.PRICELIST)).thenReturn(organisationPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        when(repository.findByProductIdAndNodeId(productId, NODE_ID_PRICELIST)).thenReturn(null);
    }

    private void mockStoreWithoutPrice(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceHelper.getGln(any())).thenReturn(NODE_ID_STORE);
        when(priceHelper.getSapSiteCode(any())).thenReturn(NODE_ID_STORE);
        when(repository.findByProductIdAndNodeId(productId, NODE_ID_STORE)).thenReturn(null);
    }

    private RetailPrice getOrganisationPrice(final String productId) {
        return PriceFactory.getOrganisationPrice(productId);
    }

    private RetailPrice getPriceListPrice(final String productId) {
        return PriceFactory.getPrice(productId);
    }

    private RetailPrice getStorePrice(final String productId) {
        return PriceFactory.getStorePrice(productId);
    }

    // wholesale price test
    @Test
    @DisplayName("Should Get Wholesale Price List Price")
    public void shouldGetWholesalePriceListPrice() {
        mockWholesalePriceList(PRODUCT_ID);
        final WholesalePrice actual = priceListPriceRetriever.getWholesalePrice(PRODUCT_ID, NODE_ID_PRICELIST);
        assertThat(actual, is(WHOLESALE_PRICE_PRICELIST));
    }

    private void mockWholesalePriceList(final String productId) {
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        mockWholesalePrice(productId, NODE_ID_PRICELIST, getWholesalePriceListPrice(productId));
    }

    private void mockWholesalePrice(final String productId, final String nodeId, final WholesalePrice result) {
        when(wholesalePriceRepository.findByProductIdAndNodeId(productId, nodeId)).thenReturn(result);
        when(priceHelper.filterWholesalePriceByNodeId(result, nodeId)).thenReturn(result);
    }

    private WholesalePrice getWholesalePriceListPrice(final String productId) {
        return PriceFactory.getWholeSaleBasicPrice(productId);
    }

    // junit for new endpoint - price listing by validfrom date
    @Test
    @DisplayName("Get Prices By Start Date Test")
    public void getPricesByStartDateTest() {
        PageRequest pageRequest = PageRequest.of(1, 2, null);
        when(priceListFilterByDateRepository.findByNodeIdInAndStartDate(NODEID, VALIDFROMDATE, VALIDTODATE, pageRequest)).thenReturn(priceList);
        final Page<PriceListingByStartDate> listingResponse = priceListPriceRetriever.getPricesByStartDate("21", VALIDFROMDATE, VALIDTODATE, pageRequest);
        assertThat(listingResponse.getTotalElements(), is(2L));
    }
}

package com.marksandspencer.price.component;

import com.marksandspencer.price.component.retriever.OrganisationPriceRetriever;
import com.marksandspencer.price.component.retriever.PriceListPriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.component.retriever.StorePriceRetriever;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

public class PriceRetrieverTest {

    @Mock
    private PriceRepository repository;

    @Mock
    private PriceHelper priceHelper;

    @Mock
    private PriceRetrieverFactory priceRetrieverFactory;

    private OrganisationPriceRetriever organisationPriceRetriever;

    private PriceListPriceRetriever priceListPriceRetriever;

    private StorePriceRetriever storePriceRetrieverGetParentHierarchy;

    private StorePriceRetriever storePriceRetriever;

    private static final String PRODUCT_ID = "123456";

    private static final String PRODUCT_ID_2 = "234567";

    private static final String PRODUCT_ID_3 = "345678";

    private static final String PRODUCT_ID_4 = "456789";

    private static final Price PRICE_ORGANISATION = PriceFactory.getOrganisationPrice(PRODUCT_ID);

    private static final String NODE_ID_ORGANISATION = "1000";

    private static final Price PRICE_PRICELIST = PriceFactory.getPrice(PRODUCT_ID);

    private static final String NODE_ID_PRICELIST = "05";

    private static final Price PRICE_STORE = PriceFactory.getStorePrice(PRODUCT_ID);

    private static final String NODE_ID_STORE = "1234";

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        organisationPriceRetriever = new OrganisationPriceRetriever(repository, priceHelper, priceRetrieverFactory, false);
        priceListPriceRetriever = new PriceListPriceRetriever(repository, priceHelper, priceRetrieverFactory, false);
        storePriceRetriever = new StorePriceRetriever(repository, priceHelper, priceRetrieverFactory, false);
        storePriceRetrieverGetParentHierarchy = new StorePriceRetriever(repository, priceHelper, priceRetrieverFactory, true);
    }

    @Test
    public void shouldGetCurrentPriceForStoreAtPriceListLevelWhenNotAtStoreLevel() {
        mockHierarchyTansversingToPriceList(PRODUCT_ID);

        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_PRICELIST));
    }

    @Test
    public void shouldGetCurrentPriceForStoreAtOrganisationLevelWhenNotAtStoreLevel() {
        mockHierarchyTansversingToOrganisation(PRODUCT_ID);

        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    public void shouldNotGetCurrentPriceForStoreAtAnyLevelDueToMissingPrice() {
        mockHierarchyTansversingToOrganisationWithNoData(PRODUCT_ID);

        final Price actual = storePriceRetrieverGetParentHierarchy.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertNull(actual);
    }

    @Test
    public void shouldGetOrganisationPrice() {
        mockOrganisation(PRODUCT_ID);

        final Price actual = organisationPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_ORGANISATION);

        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    public void shouldGetPriceListPrice() {
        mockPriceList(PRODUCT_ID);

        final Price actual = priceListPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);

        assertThat(actual, is(PRICE_PRICELIST));

    }

    @Test
    @Ignore
    // ignored from use with PriceRecord view, but can be reused for current price view.
    public void shouldGetOrganisationPriceWhenPriceListPriceIsNotAvailable() {
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);

        final Price actual = priceListPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);

        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    public void shouldNotGetAvailableHigherHierarchyPriceRecordsWhenPriceListIsNotAvailable() {
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);

        final Price actual = priceListPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);

        assertNull(actual);
    }

    @Test
    public void shouldGetStorePrice() {
        mockStore(PRODUCT_ID);

        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_STORE));
    }

    @Test
    @Ignore
    // ignored from use with PriceRecord view, but can be reused for current price view.
    public void shouldGetPriceListPriceWhenStorePriceIsNotAvailable() {
        mockPriceList(PRODUCT_ID);
        mockStoreWithoutPrice(PRODUCT_ID);

        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_PRICELIST));
    }

    @Test
    @Ignore
    // ignored from use with PriceRecord view, but can be reused for current price view.
    public void shouldGetOrganisationPriceWhenPriceListAndStorePriceIsNotAvailable() {
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);
        mockStoreWithoutPrice(PRODUCT_ID);

        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    public void shouldNotGetAvailableHigherHierarchyPriceRecordsWhenStorePriceIsNotAvailable() {
        mockOrganisation(PRODUCT_ID);
        mockPriceListWithoutPrice(PRODUCT_ID);
        mockStoreWithoutPrice(PRODUCT_ID);

        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertNull(actual);
    }

    @Test
    public void shouldGetNoPriceForOrganisationWithoutPrice() {
        mockOrganisationWithoutPrice(PRODUCT_ID);

        final Price actual = organisationPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_ORGANISATION);

        assertNull(actual);
    }

    @Test
    public void shouldOnlyGetStorePricesWhenMoreAvailableForPriceRecords() {
        mockPrices();

        final List<String> productIdList = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2, PRODUCT_ID_3, PRODUCT_ID_4);

        final List<Price> actual = storePriceRetriever.getPrices(productIdList, NODE_ID_STORE);

        assertThat(actual.size(), is(1));
    }

    private void mockPrice(final String productId, final String nodeId, final Price result) {
        when(repository.findByProductIdAndNodeId(productId, nodeId)).thenReturn(result);
        when(priceHelper.filterPriceByNodeId(result, nodeId)).thenReturn(result);
    }

    private void mockOrganisation(final String productId) {
        when(priceHelper.getOrganisationId(any())).thenReturn(NODE_ID_ORGANISATION);
        mockPrice(productId, NODE_ID_ORGANISATION, getOrganisationPrice(productId));
    }

    private void mockPrices() {
        final List<Price> storePrices = new ArrayList<>();
        storePrices.add(getStorePrice(PRODUCT_ID_3));
        when(repository.findByProductIdInAndNodeId(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2, PRODUCT_ID_3, PRODUCT_ID_4), NODE_ID_STORE)).thenReturn(storePrices);
        when(priceHelper.filterPricesByNodeId(storePrices, NODE_ID_STORE)).thenReturn(storePrices);

        final List<Price> priceListPrices = new ArrayList<>();
        priceListPrices.add(getPriceListPrice(PRODUCT_ID_2));
        when(repository.findByProductIdInAndNodeId(Arrays.asList(PRODUCT_ID, PRODUCT_ID_2, PRODUCT_ID_4), NODE_ID_PRICELIST)).thenReturn(priceListPrices);
        when(priceHelper.filterPricesByNodeId(priceListPrices, NODE_ID_PRICELIST)).thenReturn(priceListPrices);

        mockPriceList(PRODUCT_ID_2);
        mockStoreWithoutPrice(PRODUCT_ID_2);

        final List<Price> organisationPrices = new ArrayList<>();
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

    private void mockHierarchyTansversingToPriceList(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        mockPrice(productId, NODE_ID_PRICELIST, getPriceListPrice(productId));
    }


    private void mockHierarchyTansversingToOrganisation(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.PRICELIST)).thenReturn(organisationPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_ORGANISATION);
        mockPrice(productId, NODE_ID_ORGANISATION, getOrganisationPrice(productId));
    }

    private void mockHierarchyTansversingToOrganisationWithNoData(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.PRICELIST)).thenReturn(organisationPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_ORGANISATION);
        mockPrice(productId, NODE_ID_ORGANISATION, null);
    }

    private void mockStore(final String productId) {
        when(priceHelper.getSapSiteCode(any())).thenReturn(NODE_ID_STORE);
        mockPrice(productId, NODE_ID_STORE, getStorePrice(productId));
    }

    private void mockOrganisationWithoutPrice(final String productId) {
        when(priceHelper.getOrganisationId(any())).thenReturn(NODE_ID_ORGANISATION);
        when(repository.findByProductIdAndNodeId(productId, NODE_ID_ORGANISATION)).thenReturn(null);
    }

    private void mockPriceListWithoutPrice(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.PRICELIST)).thenReturn(organisationPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        when(repository.findByProductIdAndNodeId(productId, NODE_ID_PRICELIST)).thenReturn(null);
    }

    private void mockStoreWithoutPrice(final String productId) {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceHelper.getSapSiteCode(any())).thenReturn(NODE_ID_STORE);
        when(repository.findByProductIdAndNodeId(productId, NODE_ID_STORE)).thenReturn(null);
    }

    private Price getOrganisationPrice(final String productId) {
        return PriceFactory.getOrganisationPrice(productId);
    }

    private Price getPriceListPrice(final String productId) {
        return PriceFactory.getPrice(productId);
    }

    private Price getStorePrice(final String productId) {
        return PriceFactory.getStorePrice(productId);
    }

}

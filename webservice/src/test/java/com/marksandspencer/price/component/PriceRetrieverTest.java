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
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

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

    @InjectMocks
    private OrganisationPriceRetriever organisationPriceRetriever;

    @InjectMocks
    private PriceListPriceRetriever priceListPriceRetriever;

    @InjectMocks
    private StorePriceRetriever storePriceRetriever;

    private static final String PRODUCT_ID = "123456";

    private static final Price PRICE_ORGANISATION = PriceFactory.getOrganisationPrice(PRODUCT_ID);

    private static final String NODE_ID_ORGANISATION = "1000";

    private static final Price PRICE_PRICELIST = PriceFactory.getPrice(PRODUCT_ID);

    private static final String NODE_ID_PRICELIST = "05";

    private static final Price PRICE_STORE = PriceFactory.getPrice(PRODUCT_ID);

    private static final String NODE_ID_STORE = "1234";

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void shouldGetOrganisationPrice() {
        mockOrganisation();

        final Price actual = organisationPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_ORGANISATION);

        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    public void shouldGetPriceListPrice() {
        mockPriceList();

        final Price actual = priceListPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);

        assertThat(actual, is(PRICE_PRICELIST));

    }

    @Test
    public void shouldGetOrganisationPriceWhenPriceListPriceIsNotAvailable() {
        mockOrganisation();
        mockPriceListWithoutPrice();

        final Price actual = priceListPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_PRICELIST);

        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    public void shouldGetStorePrice() {
        mockStore();

        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_STORE));
    }

    @Test
    public void shouldGetPriceListPriceWhenStorePriceIsNotAvailable() {
        mockPriceList();
        mockStoreWithoutPrice();

        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_PRICELIST));
    }

    @Test
    public void shouldGetOrganisationPriceWhenPriceListAndStorePriceIsNotAvailable() {
        mockOrganisation();
        mockPriceListWithoutPrice();
        mockStoreWithoutPrice();

        final Price actual = storePriceRetriever.getPrice(PRODUCT_ID, NODE_ID_STORE);

        assertThat(actual, is(PRICE_ORGANISATION));
    }

    @Test
    public void shouldGetNoPriceForOrganisationWithoutPrice() {
        mockOrganisationWithoutPrice();

        final Price actual = organisationPriceRetriever.getPrice(PRODUCT_ID, NODE_ID_ORGANISATION);

        assertNull(actual);
    }

    private void mockPrice(final String nodeId, final Price result) {
        when(repository.findByProductIdAndNodeId(PRODUCT_ID, nodeId)).thenReturn(result);
        when(priceHelper.filterPriceByNodeId(result, nodeId)).thenReturn(result);
    }

    private void mockOrganisation() {
        when(priceHelper.getOrganisationId(any())).thenReturn(NODE_ID_ORGANISATION);
        mockPrice(NODE_ID_ORGANISATION, PRICE_ORGANISATION);
    }

    private void mockPriceList() {
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        mockPrice(NODE_ID_PRICELIST, PRICE_PRICELIST);
    }

    private void mockStore() {
        when(priceHelper.getSapSiteCode(any())).thenReturn(NODE_ID_STORE);
        mockPrice(NODE_ID_STORE, PRICE_STORE);
    }

    private void mockOrganisationWithoutPrice() {
        when(priceHelper.getOrganisationId(any())).thenReturn(NODE_ID_ORGANISATION);
        when(repository.findByProductIdAndNodeId(PRODUCT_ID, NODE_ID_ORGANISATION)).thenReturn(null);
    }

    private void mockPriceListWithoutPrice() {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.PRICELIST)).thenReturn(organisationPriceRetriever);
        when(priceHelper.getPriceListId(any())).thenReturn(NODE_ID_PRICELIST);
        when(repository.findByProductIdAndNodeId(PRODUCT_ID, NODE_ID_PRICELIST)).thenReturn(null);
    }

    private void mockStoreWithoutPrice() {
        when(priceRetrieverFactory.getParentLevelPriceRetriever(PriceEnums.Level.STORE)).thenReturn(priceListPriceRetriever);
        when(priceHelper.getSapSiteCode(any())).thenReturn(NODE_ID_STORE);
        when(repository.findByProductIdAndNodeId(PRODUCT_ID, NODE_ID_STORE)).thenReturn(null);
    }

}

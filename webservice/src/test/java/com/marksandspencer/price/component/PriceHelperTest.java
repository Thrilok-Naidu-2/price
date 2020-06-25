package com.marksandspencer.price.component;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.factory.CacheLoaderFactory;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToOrganisationCache;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("Price Helper Test")
public class PriceHelperTest {

    private static RetailPrice PRICE_1;

    private static RetailPrice PRICE_2;

    private static final String PRODUCT_ID = "123400";

    private static final String PRODUCT_ID_2 = "5678";

    private final List<String> productsIds = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private final PriceRepository priceRepository = mock(PriceRepository.class);

    private final CacheLoader cacheLoader = mock(CacheLoader.class);

    private final PriceHelper priceHelper = new PriceHelper(priceRepository, cacheLoader);

    private static final String OUTLET_NODE_ID = "05";

    private static final String MAINCHAIN_NODE_ID = "1000";

    private static List<GlnToPriceListCache> glnToPriceListCache;

    private static List<GlnToSapSiteCodeCache> glnToSapSiteCodeCache;

    private static List<GlnToOrganisationCache> glnToOrganisationCache;

    @BeforeEach
    public void setup() {
        PRICE_1 = PriceFactory.getPrice();
        PRICE_2 = PriceFactory.getPrice(PRODUCT_ID_2);
        glnToPriceListCache = CacheLoaderFactory.getGlnToPricelist();
        glnToSapSiteCodeCache = CacheLoaderFactory.getGlnToSapSiteCode();
        glnToOrganisationCache = CacheLoaderFactory.getGlnToOrganisation();
    }

    @Test
    @DisplayName("Should Get Product Ids With Store Price Not Present")
    public void shouldGetProductIdsWithStorePriceNotPresent() {
        List<String> productId = priceHelper.getProductIdsNotInPriceList(productsIds, Arrays.asList(PRICE_1));
        assertThat(PRODUCT_ID_2, is(productId.get(0)));
    }

    @Test
    @DisplayName("Should Get Price List Price For Filtered Node Id")
    public void shouldGetPriceListPriceForFilteredNodeId() {
        when(priceRepository.findByProductIdAndNodeId(PRODUCT_ID, OUTLET_NODE_ID)).thenReturn(PRICE_1);
        Price priceListPrice = priceHelper.getPriceListPrice(PRODUCT_ID, OUTLET_NODE_ID);
        assertThat(priceListPrice.getPriceHierarchies().size(), is(1));
        assertThat(priceListPrice.getPriceHierarchies().get(0).getNodeId(), is(OUTLET_NODE_ID));
    }

    @Test
    @DisplayName("Should Get Price List Id From Cache")
    public void shouldGetPriceListIdFromCache() {
        when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
        String priceListId = priceHelper.getPriceListId("001001001");
        assertThat(priceListId, is(MAINCHAIN_NODE_ID));
    }

    @Test
    @DisplayName("Should Get Organisation Id From Cache")
    public void shouldGetOrganisationIdFromCache() {
        when(cacheLoader.getGlnToOrganisationCacheList()).thenReturn(glnToOrganisationCache);
        String organisationId = priceHelper.getOrganisationIdFromGln("30");
        assertThat(organisationId, is(MAINCHAIN_NODE_ID));
    }

    @Test
    @DisplayName("Should Get Sap Site Code From Cache")
    public void shouldGetSapSiteCodeFromCache() {
        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);
        String priceListId = priceHelper.getSapSiteCode("001001001");
        assertThat(priceListId, is("000123"));
    }

    @Test
    @DisplayName("Should Get Price List Price For Products Not Having Store Price")
    public void shouldGetPriceListPriceForProductsNotHavingStorePrice() {
        when(cacheLoader.getGlnToPriceListCacheList()).thenReturn(glnToPriceListCache);
        when(priceRepository.findByProductIdInAndNodeId(Arrays.asList(PRODUCT_ID_2), MAINCHAIN_NODE_ID)).thenReturn(Arrays.asList(PRICE_2));
        List<RetailPrice> prices = priceHelper.getPriceListPriceForProductsNotHavingStorePrice(Arrays.asList(PRICE_1), productsIds, "001001001");
        assertThat(prices.size(), is(1));
        assertThat(prices.get(0).getProductId(), is(PRODUCT_ID_2));
    }
}

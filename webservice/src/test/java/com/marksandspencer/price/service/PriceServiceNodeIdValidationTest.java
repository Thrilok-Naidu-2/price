package com.marksandspencer.price.service;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.PriceRepositoryImpl;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("Price Service Node Id Validation Test")
public class PriceServiceNodeIdValidationTest {

    private PriceRetriever priceRetriever = mock(PriceRetriever.class);

    private PriceRepository priceRepository = mock(PriceRepository.class);

    private final PriceHelper pricehelper = mock(PriceHelper.class);

    private final PriceRetrieverFactory priceRetrieverFactory = mock(PriceRetrieverFactory.class);

    private PriceConfig priceConfig = mock(com.marksandspencer.price.configuration.PriceConfig.class);

    private final PriceRepositoryImpl priceRepositoryImpl = mock(PriceRepositoryImpl.class);

    private final PriceServiceImpl priceService = new PriceServiceImpl(priceRepository, pricehelper, priceRetrieverFactory, priceConfig, priceRepositoryImpl);

    private static final String OUTLET_NODE_ID = "05";

    private static final String STORE_NODE_ID = "0000012345";

    private static final String MINPRICE_NODE_ID = "A9";

    @BeforeEach
    public void setup() {
        when(priceRetrieverFactory.getPriceRetriever(any(PriceEnums.Level.class), anyBoolean())).thenReturn(priceRetriever);
        when(priceConfig.getMinpricenodeid()).thenReturn(new ArrayList<>(Arrays.asList("A9")));
    }

    @Test
    @DisplayName("Should Get True For Valid Whole Sale Price List In White List")
    public void shouldGetTrueForValidWholeSalePriceListInWhiteList() {
        assertTrue(priceService.isValidNodeId(Constant.whiteListPriceLists[0], PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    @DisplayName("Should Get False For Whole Sale Price List Not In White List")
    public void shouldGetFalseForWholeSalePriceListNotInWhiteList() {
        assertFalse(priceService.isValidNodeId(OUTLET_NODE_ID, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    @DisplayName("Should Get False For In Valid Whole Sale Price List")
    public void shouldGetFalseForInValidWholeSalePriceList() {
        assertFalse(priceService.isValidNodeId(STORE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    @DisplayName("Should Get False For Null Node Id For Whole Sale Price List")
    public void shouldGetFalseForNullNodeIdForWholeSalePriceList() {
        assertFalse(priceService.isValidNodeId(null, PriceEnums.Level.PRICELIST, Constant.WHOLESALE_PRICE));
    }

    @Test
    @DisplayName("Should Get True For Valid Retail Price Sap Site Code")
    public void shouldGetTrueForValidRetailPriceSapSiteCode() {
        when(pricehelper.getGln(Constant.STORE_ID_DEFAULT)).thenReturn(Constant.GLN);
        assertTrue(priceService.isValidNodeId(Constant.STORE_ID_DEFAULT, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get True For Valid Retail Price Gln")
    public void shouldGetTrueForValidRetailPriceGln() {
        when(pricehelper.getSapSiteCode(Constant.GLN)).thenReturn(Constant.SAP_SITE_CODE);
        assertTrue(priceService.isValidNodeId(Constant.GLN, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get False For Invalid Retail Price Store Id")
    public void shouldGetFalseForInvalidRetailPriceStoreId() {
        assertFalse(priceService.isValidNodeId(Constant.PRICELIST_ID_DEFAULT, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get False Fo Null Retail Price Store Id")
    public void shouldGetFalseFoNullRetailPriceStoreId() {
        assertFalse(priceService.isValidNodeId(null, PriceEnums.Level.STORE, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get True For Valid Retail Price List")
    public void shouldGetTrueForValidRetailPriceList() {
        assertTrue(priceService.isValidNodeId(Constant.PRICELIST_ID_DEFAULT, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get False For Retail Price List In Black List")
    public void shouldGetFalseForRetailPriceListInBlackList() {
        assertFalse(priceService.isValidNodeId(Constant.whiteListPriceLists[0], PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get False For In Valid Retail Price List")
    public void shouldGetFalseForInValidRetailPriceList() {
        assertFalse(priceService.isValidNodeId(STORE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get False For Null Node Id For Retail Price List")
    public void shouldGetFalseForNullNodeIdForRetailPriceList() {
        assertFalse(priceService.isValidNodeId(null, PriceEnums.Level.PRICELIST, Constant.RETAIL_PRICE));
    }

    @Test
    @DisplayName("Should Get True For Valid Min Price List")
    public void shouldGetTrueForValidMinPriceList() {
        assertTrue(priceService.isValidNodeId(MINPRICE_NODE_ID, PriceEnums.Level.PRICELIST, Constant.MIN_PRICE));
    }

    @Test
    @DisplayName("Should Get False For In Valid Min Price List")
    public void shouldGetFalseForInValidMinPriceList() {
        assertFalse(priceService.isValidNodeId(OUTLET_NODE_ID, PriceEnums.Level.PRICELIST, Constant.MIN_PRICE));
    }
}

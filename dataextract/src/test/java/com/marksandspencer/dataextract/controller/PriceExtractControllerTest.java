package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class PriceExtractControllerTest extends AbstractExtractControllerTest {

    private static final String PRODUCT_HIERARCHY_DATAEXTRACT_PATH = "/api/price/v1/dataextract";

    @InjectMocks
    private PriceListExtractController priceListExtractController;


    @Override
    protected AbstractExtractController getController() {
        return priceListExtractController;
    }

    @Override
    protected String getPath() {
        return PRODUCT_HIERARCHY_DATAEXTRACT_PATH;
    }
}

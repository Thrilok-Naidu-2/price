package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RetailPriceExtractControllerTest extends AbstractExtractControllerTest {

    private static final String RETAIL_PRICE_DATAEXTRACT_PATH = "/api/prices/v1/dataextract/retailpricelist?salesOrg=6000&priceList=21";

    @InjectMocks
    private RetailPriceExtractController retailPriceExtractController;

    @Override
    protected AbstractExtractController getController() {
        return retailPriceExtractController;
    }

    @Override
    protected String getPath() {
        return RETAIL_PRICE_DATAEXTRACT_PATH;
    }
}

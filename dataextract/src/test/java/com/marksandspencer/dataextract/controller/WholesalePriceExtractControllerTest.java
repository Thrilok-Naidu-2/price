package com.marksandspencer.dataextract.controller;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WholesalePriceExtractControllerTest extends AbstractExtractControllerTest {

    private static final String WHOLESALE_PRICE_DATAEXTRACT_PATH = "/api/prices/v1/dataextract/wholesalepricelist?salesOrg=6000&priceList=21";

    @InjectMocks
    WholesalePriceExtractController wholesalePriceExtractController;

    @Override
    protected AbstractExtractController getController() {
        return wholesalePriceExtractController;
    }

    @Override
    protected String getPath() {
        return WHOLESALE_PRICE_DATAEXTRACT_PATH;
    }
}

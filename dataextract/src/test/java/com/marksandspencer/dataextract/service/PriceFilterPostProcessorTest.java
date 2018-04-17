package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.testdata.PriceFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertNotNull;

@RunWith(MockitoJUnitRunner.class)
public class PriceFilterPostProcessorTest {

    @InjectMocks
    PriceFilterPostProcessor priceFilterPostProcessor;

    private static final String PRICELIST_VALUE = "21";

    private static final String SALESORG_VALUE = "6000";

    private List<String> stores = Arrays.asList("1090");

    @Test
    public void getfilterPrices() {
        assertNotNull(priceFilterPostProcessor.filterPrices(PriceFactory.buildRetailPriceDataAsList(), SALESORG_VALUE, PRICELIST_VALUE, stores));
    }
}
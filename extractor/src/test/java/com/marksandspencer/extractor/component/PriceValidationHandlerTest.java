package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("Price Validation Handler Test")
public class PriceValidationHandlerTest {

    @Mock
    private PriceHelper priceHelper;

    @InjectMocks
    PriceValidationHandler priceValidationHandler;

    public static final String NON_CONTIGUOUS_PRICES_FOUND_MESSAGE = "Non contiguous prices found ";

    public static final String OVERLAPPING_PRICES_FOUND_MESSAGE = "Overlapping prices found ";

    @Test
    @DisplayName("Should Check For Non Contiguous Prices")
    public void shouldCheckForNonContiguousPrices() {
        final Price nonContiguousPrice = PriceListPriceFactory.buildNonContiguousPrice();
        priceValidationHandler.validatePrices(nonContiguousPrice);
        verify(priceHelper, times(1)).logErrorMessage(NON_CONTIGUOUS_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildPastPriceInfo(), PriceHierarchyFactory.buildCurrentPriceInfo());
    }

    @Test
    @DisplayName("Should Check For Overlapping Prices")
    public void shouldCheckForOverlappingPrices() {
        final Price overlappingPrice = PriceListPriceFactory.buildOverlappingPrice();
        priceValidationHandler.validatePrices(overlappingPrice);
        verify(priceHelper, times(1)).logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildOverlappingVka0Layer().get(0), PriceHierarchyFactory.buildOverlappingVka0Layer().get(1));
        verify(priceHelper, times(1)).logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildOverlappingVkp0Layer().get(0), PriceHierarchyFactory.buildOverlappingVkp0Layer().get(1));
        verify(priceHelper, times(1)).logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildOverlappingVkp0Layer().get(0), PriceHierarchyFactory.buildOverlappingVkp0Layer().get(2));
        verify(priceHelper, times(1)).logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildOverlappingVkp0Layer().get(1), PriceHierarchyFactory.buildOverlappingVkp0Layer().get(2));
    }

    @Test
    @DisplayName("Should Not Check For Non Contiguous Prices In Vka 0")
    public void shouldNotCheckForNonContiguousPricesInVka0() {
        final Price nonContiguousPrice = PriceListPriceFactory.buildNonContiguousPrice();
        priceValidationHandler.validatePrices(nonContiguousPrice);
        verify(priceHelper, times(0)).logErrorMessage(NON_CONTIGUOUS_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildVka0PriceInfo(PriceValues.START_OF_2016, PriceValues.END_OF_2016), PriceHierarchyFactory.buildVka0PriceInfo(PriceValues.START_OF_2018, PriceValues.END_OF_2018));
    }

    @Test
    @DisplayName("Should Not Check For Non Overlapping Prices")
    public void shouldNotCheckForNonOverlappingPrices() {
        final Price contiguousPrice = PriceListPriceFactory.buildOrderedPrice();
        priceValidationHandler.validatePrices(contiguousPrice);
        verify(priceHelper, times(0)).logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2017, PriceValues.END_OF_2017), PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2018, PriceValues.START_OF_2018));
        verify(priceHelper, times(0)).logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2018, PriceValues.END_OF_2018), PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2019, PriceValues.END_OF_TIME));
        verify(priceHelper, times(0)).logErrorMessage(OVERLAPPING_PRICES_FOUND_MESSAGE, PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2017, PriceValues.END_OF_2017), PriceHierarchyFactory.buildPrice(PriceValues.START_OF_2019, PriceValues.END_OF_TIME));
    }
}

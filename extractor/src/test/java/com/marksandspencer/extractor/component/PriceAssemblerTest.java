package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.MultipleHierarchyPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Price Assembler Test")
public class PriceAssemblerTest {

    @InjectMocks
    private PriceAssembler priceAssembler;

    @Mock
    private PriceHelper priceHelper;

    /*@InjectMocks
	private PriceHelper priceHelperBean;

	@InjectMocks
	private PriceArranger priceArranger;*/
    @InjectMocks
    private PriceValidityDatesHandler priceValidityDatesHandler;

    private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

    @Test
    @DisplayName("Should Return Dates In Sequence")
    public void shouldReturnDatesInSequence() {
        Price price = PriceListPriceFactory.buildUnorderedOutOfDatePrice();
        Price expectedPrice = PriceListPriceFactory.buildOrderedPrice();
        List<PriceByCurrency> expectedPriceByCurrencyList = expectedPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency();
        final Price priceWithValidityDatesUpdatedForTimestamp = PriceListPriceFactory.buildUnorderedPrice();
        when(priceHelper.arrangePriceByCurrencyDatesInSequence(priceWithValidityDatesUpdatedForTimestamp.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency())).thenReturn(expectedPriceByCurrencyList);
        Price updatedPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(price);
        assertThat(updatedPrice, is(expectedPrice));
    }

    @Test
    @DisplayName("Should Return Price With Merged Dates")
    public void shouldReturnPriceWithMergedDates() {
        final Price existingPrice = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();
        final Price mergedPrice = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecords();
        final PriceHierarchy existingPriceListPriceHierarchy = existingPrice.getPriceHierarchies().get(0);
        final Price expected = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecords();
        PriceAssembler priceAssemblerObj = generatePriceAssembler();
        final ReconciliationData reconciliationData = PriceListPriceFactory.buildReconciliationData(PriceValues.MESSAGE_ID_2019, PriceValues.IDOC_NUMBER_0000001688445940, PriceValues.CREATED_TIMESTAMP_START_OF_2017);
        Price actualPrice = priceAssemblerObj.returnPriceWithExistingAndNewDatesMerged(mergedPrice, existingPriceListPriceHierarchy, existingPriceListPriceHierarchy.getLastUpdated());
        assertEquals(expected, actualPrice);
    }

    private PriceAssembler generatePriceAssembler() {
        PriceArranger priceArranger = new PriceArranger(priceValidityDatesHandler);
        PriceHelper priceHelperBeanObj = new PriceHelper(priceArranger);
        PriceAssembler priceAssemblerObj = new PriceAssembler(priceHelperBeanObj);
        return priceAssemblerObj;
    }
}

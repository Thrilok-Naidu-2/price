package com.marksandspencer.extractor.component.helper;

import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceInfoFactoryBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.MultipleHierarchyPriceFactory;
import com.marksandspencer.extractor.utils.ObjectUtils;
import org.javers.core.diff.Diff;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

@ExtendWith(MockitoExtension.class)
/*@Test
    public void shouldReturnDatesInSequence() {
        Price expectedPrice = PriceListPriceFactory.buildUnorderedPrice();
        List<PriceByCurrency> expectedPriceByCurrencyList = expectedPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency();
        Price priceWithValidityDatesUpdatedForTimestamp = PriceListPriceFactory.buildUnorderedPrice();

        List<PriceByCurrency> actualPriceByCurrencyList = priceHelper.arrangePriceByCurrencyDatesInSequence(priceWithValidityDatesUpdatedForTimestamp.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency());

        assertEquals(expectedPriceByCurrencyList, actualPriceByCurrencyList);

    }*/
@DisplayName("Price Helper Test")
public class PriceHelperTest {

    private static final String NODE_ID_Z200 = "1000";

    @InjectMocks
    private PriceHelper priceHelper;

    /*
	@Test
	public void shouldReturnPriceInfoWithSplitandMergedDates() {
		List<PriceInfo> priceInfoList = Arrays.asList(PriceInfoFactoryBuilder.buildPriceInfoValidToEndOfTime());
		List<PriceInfo> updatedPriceInfoList = Arrays.asList(PriceInfoFactoryBuilder.buildUpdatedPriceInfo());
		List<PriceInfo> expectedPriceInfo = PriceInfoFactoryBuilder.buildMergedPriceInfoList();

		//ReflectionTestUtils.setField(priceListner, "priceMessageHandler", priceMessageHandler);
		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(priceInfoList, updatedPriceInfoList);

		assertEquals(expectedPriceInfo, mergedPriceInfoDates);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDates() {
		List<PriceInfo> priceInfoList = Arrays.asList(PriceInfoFactoryBuilder.buildPriceInfo());
		List<PriceInfo> mergedPriceInfoList = priceHelper.splitAndMergeDates(priceInfoList, priceInfoList);

		assertEquals(priceInfoList, mergedPriceInfoList);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameValidFromDates() {
		List<PriceInfo> existingPriceInfo = Arrays.asList(PriceInfoFactoryBuilder.buildPriceInfo());
		List<PriceInfo> newPriceInfo = Arrays.asList(PriceInfoFactoryBuilder.buildExpectedPriceInfoWithValidFromDateSameAsNewPriceInfo());
		List<PriceInfo> expectedPriceInfo = Arrays.asList(PriceInfoFactoryBuilder.buildActualPriceInfoWithValidFromDateSameAsNewPriceInfo());

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		assertEquals(expectedPriceInfo, mergedPriceInfoDates);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDatesAndDifferentAmount() {
		List<PriceInfo> existingPriceInfo = Arrays.asList(PriceInfoFactoryBuilder.buildPriceInfo());
		List<PriceInfo> newPriceInfo = Arrays.asList(PriceInfoFactoryBuilder.buildExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount());

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		assertEquals(newPriceInfo, mergedPriceInfoDates);
	}
*/
    @Test
    @DisplayName("Should Return Price Filtered As Empty")
    public void shouldReturnPriceFilteredAsEmpty() {
        final Price price = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();
        final List<PriceHierarchy> filteredPriceHierarchy = new ArrayList();
        List<PriceHierarchy> priceHierarchies = priceHelper.filterByNodeId(price, "");
        assertEquals(filteredPriceHierarchy, priceHierarchies);
    }

    @Test
    @DisplayName("Should Return Price Filtered As Per Hierarchy")
    public void shouldReturnPriceFilteredAsPerHierarchy() {
        final Price price = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();
        final List<PriceHierarchy> filteredPriceHierarchy = Arrays.asList(PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build()));
        List<PriceHierarchy> priceHierarchies = priceHelper.filterByNodeId(price, NODE_ID_Z200);
        assertEquals(filteredPriceHierarchy, priceHierarchies);
    }

    @Test
    @DisplayName("Should Arranged Dates In Sequencefor Products Having Two Retail Price And One Temporary Price Reduction")
    public void shouldArrangedDatesInSequenceforProductsHavingTwoRetailPriceAndOneTemporaryPriceReduction() {
        List<PriceInfo> newPriceInfoList = PriceInfoFactoryBuilder.buildNewPriceInfoList();
        List<PriceInfo> actualDatesInSequence = priceHelper.arrangeDatesInSequence(newPriceInfoList);
        List<PriceInfo> expectedDatesinSequence = PriceInfoFactoryBuilder.buildExpectedArrangedPriceInfoList();
        assertEquals(expectedDatesinSequence, actualDatesInSequence);
    }

    @Test
    @DisplayName("Should Arranged Dates In Sequencefor Products Having One Temporary Price Reduction And One Retail Price")
    public void shouldArrangedDatesInSequenceforProductsHavingOneTemporaryPriceReductionAndOneRetailPrice() {
        List<PriceInfo> newPriceInfoList = PriceInfoFactoryBuilder.buildNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList();
        List<PriceInfo> actualDatesInSequence = priceHelper.arrangeDatesInSequence(newPriceInfoList);
        List<PriceInfo> expectedDatesinSequence = PriceInfoFactoryBuilder.buildExpectedNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList();
        assertEquals(expectedDatesinSequence, actualDatesInSequence);
    }

    @Test
    @DisplayName("Should Arranged Dates In Sequencefor Products Starting With One Temporary Price Reduction And Two Retail Price")
    public void shouldArrangedDatesInSequenceforProductsStartingWithOneTemporaryPriceReductionAndTwoRetailPrice() {
        List<PriceInfo> newPriceInfoList = PriceInfoFactoryBuilder.buildNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList();
        List<PriceInfo> actualDatesInSequence = priceHelper.arrangeDatesInSequence(newPriceInfoList);
        List<PriceInfo> expectedDatesinSequence = PriceInfoFactoryBuilder.buildExpectedNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList();
        assertEquals(expectedDatesinSequence, actualDatesInSequence);
    }

    @Test
    @DisplayName("Should Return Price Info With Merge Price Info")
    public void shouldReturnPriceInfoWithMergePriceInfo() {
        List<PriceInfo> vkp0PriceInfoList = Arrays.asList(PriceInfoFactoryBuilder.buildVkp0PriceInfo());
        List<PriceInfo> vka0PriceInfoList = Arrays.asList(PriceInfoFactoryBuilder.buildVka0PriceInfo());
        List<PriceInfo> expectedPriceInfo = PriceInfoFactoryBuilder.buildMergedLayersPriceInfoList();
        List<PriceInfo> mergedPriceInfoDates = priceHelper.mergePriceInfo(vkp0PriceInfoList, vka0PriceInfoList);
        assertEquals(expectedPriceInfo, mergedPriceInfoDates);
    }

    private void assertEquals(final Object obj1, final Object obj2) {
        final Diff diff = ObjectUtils.getDiffOfObjects(obj1, obj2);
        assertThat(diff.getChanges().size(), is(0));
    }
}

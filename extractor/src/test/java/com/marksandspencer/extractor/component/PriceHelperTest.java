package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoFactoryBuilder;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.price.MultipleHierarchyPriceFactory;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import com.marksandspencer.extractor.utils.ObjectUtils;

import org.javers.core.diff.Diff;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;



@RunWith(MockitoJUnitRunner.class)
public class PriceHelperTest {

	private static final String NODE_ID_Z200 = "1000";

	private static final String NODE_ID_Z205 = "05";

    @InjectMocks
    private PriceHelper priceHelper;

	@InjectMocks
	private PriceInfoFactoryBuilder priceInfoFactoryBuilder;

	@InjectMocks
	private PriceAssembler priceAssembler;

	@InjectMocks
	private PriceArranger priceArranger;

	@InjectMocks
	private PriceValidityDatesHandler priceValidityDatesHandler;

	@Mock
	private PeriodOfTime periodOfTime;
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
	public void shouldReturnPriceFilteredAsPerHierarchy() {
		final Price price = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();

		final List<PriceHierarchy> filteredPriceHierarchy = Arrays.asList(PriceHierarchyFactory.buildOrganisationPriceHierarchy(PriceValues.CREATED_TIMESTAMP_START_OF_2018, new PriceInfoBuilder().build()));
		List<PriceHierarchy> priceHierarchies = priceHelper.filterByNodeId(price, NODE_ID_Z200);

		assertEquals(filteredPriceHierarchy, priceHierarchies);
	}

	@Test
	public void shouldArrangedDatesInSequenceforProductsHavingTwoRetailPriceAndOneTemporaryPriceReduction() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactoryBuilder.buildNewPriceInfoList();
		List<PriceInfo> actualDatesInSequence = priceHelper.arrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactoryBuilder.buildExpectedArrangedPriceInfoList();

		assertEquals(expectedDatesinSequence, actualDatesInSequence);
	}

	@Test
	public void shouldArrangedDatesInSequenceforProductsHavingOneTemporaryPriceReductionAndOneRetailPrice() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactoryBuilder.buildNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList();
		List<PriceInfo> actualDatesInSequence = priceHelper.arrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactoryBuilder.buildExpectedNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList();

		assertEquals(expectedDatesinSequence, actualDatesInSequence);
	}

	@Test
	public void shouldArrangedDatesInSequenceforProductsStartingWithOneTemporaryPriceReductionAndTwoRetailPrice() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactoryBuilder.buildNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList();
		List<PriceInfo> actualDatesInSequence = priceHelper.arrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactoryBuilder.buildExpectedNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList();

		assertEquals(expectedDatesinSequence, actualDatesInSequence);
	}

	@Test
	public void shouldReturnPriceInfoWithMergePriceInfo() {
		List<PriceInfo> vkp0PriceInfoList = Arrays.asList(PriceInfoFactoryBuilder.buildVkp0PriceInfo());
		List<PriceInfo> vka0PriceInfoList = Arrays.asList(PriceInfoFactoryBuilder.buildVka0PriceInfo());

		List<PriceInfo> expectedPriceInfo = PriceInfoFactoryBuilder.buildMergedLayersPriceInfoList();
		List<PriceInfo> mergedPriceInfoDates = priceHelper.mergePriceInfo(vkp0PriceInfoList, vka0PriceInfoList);

		assertEquals(expectedPriceInfo, mergedPriceInfoDates);
	}



	private void assertEquals(final Object obj1, final Object obj2) {
		final Diff diff = ObjectUtils.getDiffOfObjects(obj1, obj2);
		assertThat(diff.getChanges()).hasSize(0);
	}


	@Test
	public void shouldReturnPriceWithMergedDates() {
		final Price existingPrice = MultipleHierarchyPriceFactory.getPriceListAndOrganisationPrice();
		final Price mergedPrice = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecords();
		final PriceHierarchy existingPriceListPriceHierarchy = existingPrice.getPriceHierarchies().get(0);
		final Price expected = PriceListPriceFactory.buildPriceWithCurrentAndFutureDatedRecords();

		ReflectionTestUtils.setField(priceArranger, "priceValidityDatesHandler", priceValidityDatesHandler);
		ReflectionTestUtils.setField(priceHelper, "priceArranger", priceArranger);
		ReflectionTestUtils.setField(priceAssembler, "priceHelper", priceHelper);

		Price actualPrice = priceAssembler.returnPriceWithExistingAndNewDatesMerged(mergedPrice, existingPriceListPriceHierarchy, PriceValues.MESSAGE_ID_2019);

		assertEquals(expected, actualPrice);
	}

    /*@Test
    public void shouldReturnDatesInSequence() {
        Price expectedPrice = PriceListPriceFactory.buildUnorderedPrice();
        List<PriceByCurrency> expectedPriceByCurrencyList = expectedPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency();
        Price priceWithValidityDatesUpdatedForTimestamp = PriceListPriceFactory.buildUnorderedPrice();

        List<PriceByCurrency> actualPriceByCurrencyList = priceHelper.arrangePriceByCurrencyDatesInSequence(priceWithValidityDatesUpdatedForTimestamp.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency());

        assertEquals(expectedPriceByCurrencyList, actualPriceByCurrencyList);

    }*/
}

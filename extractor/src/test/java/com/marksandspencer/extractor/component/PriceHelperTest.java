package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoFactory;
import com.marksandspencer.extractor.utils.ObjectUtils;
import org.javers.core.diff.Diff;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class PriceHelperTest {

	@InjectMocks
	private PriceHelper priceHelper;

	public void assertEquals(final Object obj1, final Object obj2) {
		final Diff diff = ObjectUtils.getDiffOfObjects(obj1, obj2);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Before
	public void setup() {
		priceHelper.setCreatedTimestamp(Instant.now());
	}

	@Test
	public void shouldReturnPriceInfoWithSplitandMergedDates() {
		List<PriceInfo> priceInfoList = PriceInfoFactory.buildPriceInfoList();
		List<PriceInfo> updatedPriceInfoList = PriceInfoFactory.buildUpdatedPriceInfoList();
		List<PriceInfo> expectedPriceInfo = PriceInfoFactory.buildMergedPriceInfoList();
		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(priceInfoList, updatedPriceInfoList);

		assertEquals(expectedPriceInfo, mergedPriceInfoDates);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDates() {
		List<PriceInfo> priceInfoList = PriceInfoFactory.buildPriceInfoList();
		List<PriceInfo> mergedPriceInfoList = priceHelper.splitAndMergeDates(priceInfoList, priceInfoList);

		assertEquals(priceInfoList, mergedPriceInfoList);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameValidFromDates() {
		List<PriceInfo> existingPriceInfo = PriceInfoFactory.buildPriceInfoList();
		List<PriceInfo> newPriceInfo = PriceInfoFactory.buildExpectedPriceInfoWithValidFromDateSameAsNewPriceInfoList();
		List<PriceInfo> expectedPriceInfo = PriceInfoFactory.buildActualPriceInfoWithValidFromDateSameAsNewPriceInfoList();

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		assertEquals(expectedPriceInfo, mergedPriceInfoDates);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDatesAndDifferentAmount() {
		List<PriceInfo> existingPriceInfo = PriceInfoFactory.buildPriceInfoList();
		List<PriceInfo> newPriceInfo = PriceInfoFactory.buildExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmountList();

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		assertEquals(newPriceInfo, mergedPriceInfoDates);
	}


	@Test
	public void shouldReturnPriceFilteredAsPerHierarchy() {
		final Price price = PriceFactory.getPriceWithMainChainAndOutletSite();
		final List<PriceHierarchy> filteredPriceHierarchy = PriceHierarchyFactory.buildFilteredPriceWithOutletSiteList();
		List<PriceHierarchy> priceHierarchies = priceHelper.filterByHierarchyType(price, Constant.OUTLET);

		assertEquals(filteredPriceHierarchy, priceHierarchies);
	}


	@Test
	public void shouldArrangedDatesInSequenceforProductsHavingTwoRetailPriceAndOneTemporaryPriceReduction() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.buildNewPriceInfoList();
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.buildExpectedArrangedPriceInfoList();

		assertEquals(expectedDatesinSequence, actualDatesInSequence);
	}

	@Test
	public void shouldArrangedDatesInSequenceforProductsHavingOneTemporaryPriceReductionAndOneRetailPrice() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.buildNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList();
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.buildExpectedNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPriceList();

		assertEquals(expectedDatesinSequence, actualDatesInSequence);
	}

	@Test
	public void shouldArrangedDatesInSequenceforProductsStartingWithOneTemporaryPriceReductionAndTwoRetailPrice() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.buildNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList();
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.buildExpectedNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPriceList();

		assertEquals(expectedDatesinSequence, actualDatesInSequence);
	}

	@Test
	public void shouldFilterPastDatesAndArrangeDatesInSequence() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.buildNewPriceInfoProductsWithPastCurrentAndFutureRecordsList();
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.buildExpectedPriceInfoProductsWithPastCurrentAndFutureRecordsList();

		assertEquals(expectedDatesinSequence, actualDatesInSequence);
	}
}

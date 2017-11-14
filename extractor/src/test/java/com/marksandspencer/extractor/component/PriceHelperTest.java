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
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class PriceHelperTest {

	private static final String NODE_ID_Z200 = "1000";

	private static final String NODE_ID_Z205 = "05";

	@InjectMocks
	private PriceHelper priceHelper;

	@Before
	public void setup() {
		priceHelper.setCreatedTimestamp(Instant.now());
	}

	@Test
	public void shouldReturnPriceInfoWithSplitandMergedDates() {
		List<PriceInfo> priceInfoList = Arrays.asList(PriceInfoFactory.buildPriceInfo());
		List<PriceInfo> updatedPriceInfoList = Arrays.asList(PriceInfoFactory.buildUpdatedPriceInfo());
		List<PriceInfo> expectedPriceInfo = PriceInfoFactory.buildMergedPriceInfoList();
		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(priceInfoList, updatedPriceInfoList);

		assertEquals(expectedPriceInfo, mergedPriceInfoDates);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDates() {
		List<PriceInfo> priceInfoList = Arrays.asList(PriceInfoFactory.buildPriceInfo());
		List<PriceInfo> mergedPriceInfoList = priceHelper.splitAndMergeDates(priceInfoList, priceInfoList);

		assertEquals(priceInfoList, mergedPriceInfoList);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameValidFromDates() {
		List<PriceInfo> existingPriceInfo = Arrays.asList(PriceInfoFactory.buildPriceInfo());
		List<PriceInfo> newPriceInfo = Arrays.asList(PriceInfoFactory.buildExpectedPriceInfoWithValidFromDateSameAsNewPriceInfo());
		List<PriceInfo> expectedPriceInfo = Arrays.asList(PriceInfoFactory.buildActualPriceInfoWithValidFromDateSameAsNewPriceInfo());

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		assertEquals(expectedPriceInfo, mergedPriceInfoDates);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDatesAndDifferentAmount() {
		List<PriceInfo> existingPriceInfo = Arrays.asList(PriceInfoFactory.buildPriceInfo());
		List<PriceInfo> newPriceInfo = Arrays.asList(PriceInfoFactory.buildExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount());

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		assertEquals(newPriceInfo, mergedPriceInfoDates);
	}


	@Test
	public void shouldReturnPriceFilteredAsPerHierarchy() {
		final Price price = PriceFactory.getPriceWithMainChainAndOutletSite();

		final List<PriceHierarchy> filteredPriceHierarchy = Arrays.asList(PriceHierarchyFactory.buildFilteredPriceWithOutletSite());
		List<PriceHierarchy> priceHierarchies = priceHelper.filterByNodeId(price, NODE_ID_Z205);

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

	private void assertEquals(final Object obj1, final Object obj2) {
		final Diff diff = ObjectUtils.getDiffOfObjects(obj1, obj2);
		assertThat(diff.getChanges()).hasSize(0);
	}
}

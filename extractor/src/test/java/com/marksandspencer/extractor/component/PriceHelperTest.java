package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.factory.PriceInfoFactory;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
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

	@Test
	public void shouldReturnPriceInfoWithSplitandMergedDates() {
		List<PriceInfo> existingPriceInfo = PriceFactory.getExistingPriceInfo();
		List<PriceInfo> newPriceInfo = PriceFactory.getNewPriceInfo();
		List<PriceInfo> expectedPriceInfo = PriceFactory.getMergedPriceInfoDates();
		priceHelper.setCreatedTimestamp(Instant.now());
		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPriceInfo, mergedPriceInfoDates);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDates() {
		List<PriceInfo> existingPriceInfo = PriceInfoFactory.getExpectedPriceInfoWithDatesSameAsNewPriceInfo();
		List<PriceInfo> newPriceInfo = PriceInfoFactory.getNewPriceInfoWithDatesSameAsExistingPriceInfo();
		List<PriceInfo> expectedPriceInfo = PriceInfoFactory.getActualPriceInfoWithDatesSameAsNewPriceInfo();

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPriceInfo, mergedPriceInfoDates);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameValidFromDates() {
		List<PriceInfo> existingPriceInfo = PriceInfoFactory.getExpectedPriceInfoWithValidFromDateSameAsNewPriceInfo();
		List<PriceInfo> newPriceInfo = PriceInfoFactory.getNewPriceInfoWitValidFromhDateSameAsExistingPriceInfo();
		List<PriceInfo> expectedPriceInfo = PriceInfoFactory.getActualPriceInfoWithValidFromDateSameAsNewPriceInfo();

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPriceInfo, mergedPriceInfoDates);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldReturnPriceInfoExistingPriceAndNewPriceHavingSameDatesAndDifferentAmount() {
		List<PriceInfo> existingPriceInfo = PriceInfoFactory.getExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount();
		List<PriceInfo> newPriceInfo = PriceInfoFactory.getNewPriceInfoWithDatesSameAsExistingPriceInfoAndDifferentAmount();
		List<PriceInfo> expectedPriceInfo = PriceInfoFactory.getActualPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount();

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPriceInfo, mergedPriceInfoDates);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldReturnPriceInfoForFutureExistingAndNewDates() {
		List<PriceInfo> existingPriceInfo = PriceInfoFactory.getExistingPriceInfoWithFutureDate();
		List<PriceInfo> newPriceInfo = PriceInfoFactory.getNewPriceInfoWithFutureDate();
		List<PriceInfo> expectedPriceInfo = PriceInfoFactory.getActualNewPriceInfoWithFutureDate();
		priceHelper.setCreatedTimestamp(Instant.now());

		List<PriceInfo> mergedPriceInfoDates = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);

		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedPriceInfo, mergedPriceInfoDates);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldReturnPriceFilteredAsPerHierarchy() {
		final Price price = PriceFactory.getPriceWithMainChainAndOutletSite();
		final List<PriceHierarchy> filteredPriceHierarchy  = PriceFactory.getFilteredPriceWithOutletSite();
		List<PriceHierarchy> priceHierarchies = priceHelper.filterByHierarchyType(price, "OUTLET");

		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(filteredPriceHierarchy, priceHierarchies);
		assertThat(diff.getChanges()).hasSize(0);
	}


	@Test
	public void shouldArrangedDatesInSequenceforProductsHavingTwoRetailPriceAndOneTemporaryPriceReduction() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.getNewPriceInfo();
		priceHelper.setCreatedTimestamp(Instant.now());
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.getExpectedArrangedPriceInfo();
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedDatesinSequence, actualDatesInSequence);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldArrangedDatesInSequenceforProductsHavingOneTemporaryPriceReductionAndOneRetailPrice() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.getNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPrice();
		priceHelper.setCreatedTimestamp(Instant.now());
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.getExpectedNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPrice();
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedDatesinSequence, actualDatesInSequence);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldArrangedDatesInSequenceforProductsStartingWithOneTemporaryPriceReductionAndTwoRetailPrice() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.getNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPrice();
		priceHelper.setCreatedTimestamp(Instant.now());
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.getExpectedNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPrice();
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedDatesinSequence, actualDatesInSequence);
		assertThat(diff.getChanges()).hasSize(0);
	}

	@Test
	public void shouldFilterPastDatesAndArrangeDatesInSequence() {
		List<PriceInfo> newPriceInfoList = PriceInfoFactory.getNewPriceInfoProductsWithPastCurrentAndFutureRecords();
		priceHelper.setCreatedTimestamp(Instant.now());
		List<PriceInfo> actualDatesInSequence = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfoList);
		List<PriceInfo> expectedDatesinSequence = PriceInfoFactory.getExpectedPriceInfoProductsWithPastCurrentAndFutureRecords();
		final Javers javers = JaversBuilder.javers().build();
		final Diff diff = javers.compare(expectedDatesinSequence, actualDatesInSequence);
		assertThat(diff.getChanges()).hasSize(0);
	}
}

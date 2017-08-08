package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceFactory;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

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

	//TODO
	/*public void shouldArrangedDatesInSequence() {

	}*/
}

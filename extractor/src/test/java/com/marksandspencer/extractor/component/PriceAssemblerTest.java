package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.junit.Assert.assertThat;
import static org.hamcrest.CoreMatchers.is;



@RunWith(MockitoJUnitRunner.class)
public class PriceAssemblerTest {

	@InjectMocks
	private PriceAssembler priceAssembler;

	@Mock
	private PriceHelper priceHelper;

	@Test
	public void shouldTestFilterPastDatesAndArrangeDatesInSequence() {
		Price price = PriceFactory.getPriceWithMainChainSiteAndRetailAndTpr();
		List<PriceInfo> priceInfoList = price.getPriceHierarchies().get(0).getPriceInfoList();

		Price expectedPrice = PriceFactory.getExpectedPriceWithMainChainSiteAndRetailAndTpr();
		List<PriceInfo> expectedPriceInfoList = expectedPrice.getPriceHierarchies().get(0).getPriceInfoList();

		when(priceHelper.filterPastDatesAndArrangeDatesInSequence(priceInfoList, price.getCreatedTimeStamp())).thenReturn(expectedPriceInfoList);
		Price updatedPrice  = priceAssembler.returnPriceWithValidDatesArrangedinSequence(price);

		assertThat(updatedPrice, is(expectedPrice));

	}

	@Test
	public void shouldAssembleEmptyPrice() {
		final Price expected = PriceFactory.buildEmptyPrice();
		when(priceHelper.filterPastDatesAndArrangeDatesInSequence(Collections.emptyList(), expected.getCreatedTimeStamp())).thenReturn(Collections.emptyList());
		final Price actual = priceAssembler.returnPriceWithValidDatesArrangedinSequence(expected);

		assertThat(actual, is(expected));
	}
}


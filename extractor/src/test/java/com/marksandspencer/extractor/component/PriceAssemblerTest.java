package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.factory.PriceFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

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

	private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";


	@Test
	public void shouldReturnDatesInSequence() {
		Price price = PriceFactory.getPriceWithMainChainSiteAndRetailAndTpr();
		List<PriceInfo> priceInfoList = price.getPriceHierarchies().get(0).getPriceInfoList();

		Price expectedPrice = PriceFactory.getExpectedPriceWithMainChainSiteAndRetailAndTpr();
		List<PriceInfo> expectedPriceInfoList = expectedPrice.getPriceHierarchies().get(0).getPriceInfoList();

		when(priceHelper.arrangeDatesInSequence(priceInfoList, price.getCreatedTimeStamp())).thenReturn(expectedPriceInfoList);
		Price updatedPrice  = priceAssembler.returnPriceWithValidDatesArrangedinSequence(price, MESSAGE_ID);

		assertThat(updatedPrice, is(expectedPrice));

	}
}


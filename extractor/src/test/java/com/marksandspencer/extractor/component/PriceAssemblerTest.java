package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;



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

		Price expectedPrice = PriceFactory.getExpectedPriceWithMainChainSiteAndRetailAndTpr();
		List<PriceByCurrency> expectedPriceByCurrencyList = expectedPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrencyList();

		final Price priceWithValidityDatesUpdatedForTimestamp = PriceFactory.getPriceWithTimestampUpdatedValidityDatesWithMainChainSiteAndRetailAndTpr();

		when(priceHelper.arrangePriceByCurrencyDatesInSequence(priceWithValidityDatesUpdatedForTimestamp.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrencyList())).thenReturn(expectedPriceByCurrencyList);
		Price updatedPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(price, MESSAGE_ID);

		assertThat(updatedPrice, is(expectedPrice));

	}
}


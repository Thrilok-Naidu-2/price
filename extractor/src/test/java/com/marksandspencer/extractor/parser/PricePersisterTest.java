package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.mongodb.core.MongoOperations;

import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PricePersisterTest {


	@InjectMocks
	private PricePersister pricePersister;

	@Mock
	private PriceRepository mockPriceRepository;

	@Mock
	private PriceRepositoryImpl mockPriceRepositoryImpl;

	@Test
	public void shouldSaveNewPrice() {
		final Price newPrice = PriceFactory.getPrice();
		final List<Price> newPriceList = PriceFactory.getPriceList(newPrice);
		when(mockPriceRepository.findByProductId(any())).thenReturn(null);
		pricePersister.savePrice(newPriceList);
		verify(mockPriceRepository, times(1)).save(newPrice);
	}

	@Test
	public void shouldUpdatePriceWithNewHierarchyType() {
		final Price newPrice = PriceFactory.getPrice();
		final List<Price> newPriceList = PriceFactory.getPriceList(newPrice);
		final Price existingPrice = PriceFactory.getExistingPrice();
		when(mockPriceRepository.findByProductId(any())).thenReturn(existingPrice);
		pricePersister.savePrice(newPriceList);
		verify(mockPriceRepositoryImpl, times(1)).updateHierarchy(newPrice);
		verify(mockPriceRepositoryImpl, times(0)).removePriceHierarchy(any(), any());
	}

	@Test
	public void shouldUpdatePriceHierarchyWithLatestPriceDetails() {
		final Price newPrice = PriceFactory.getPrice();
		final List<Price> newPriceList = PriceFactory.getPriceList(newPrice);
		final Price existingPrice = PriceFactory.getExistingPriceWithSameHierarchyType();
		when(mockPriceRepository.findByProductId(any())).thenReturn(existingPrice);
		pricePersister.savePrice(newPriceList);
		verify(mockPriceRepositoryImpl, times(1)).removePriceHierarchy(any(), any());
		verify(mockPriceRepositoryImpl, times(1)).updateHierarchy(newPrice);
	}
}

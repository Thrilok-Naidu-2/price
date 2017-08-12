package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import java.util.List;


import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PriceMessageUpdateHandlerTest {

	@Mock
	private PriceRepository priceRepository;

	@Mock
	private PriceRepositoryImpl priceRepositoryImpl;

	@Mock
	private PriceHelper priceHelper;

	@Mock
	private PriceAssembler priceAssembler;

	@InjectMocks
	private PriceMessageUpdateHandler priceMessageUpdateHandler;

	@Test
	public void shouldSaveNewPrice() {
		final Price newPrice = PriceFactory.getPriceWithMainChainSite();
		List<Price> priceList = getPrice();
		when(priceRepository.findByProductId(anyString())).thenReturn(null);
		when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
		when(priceAssembler.returnPriceWithDatesArrangedinSequence()).thenReturn(newPrice);
		priceMessageUpdateHandler.processPrice(priceList);
		verify(priceRepository, times(1)).save(newPrice);
	}

	@Test
	public void shouldUpdateExistingPriceForNewHierarchyType() {
		final Price existingPrice = PriceFactory.getExistingPrice();
		List<Price> priceList = getPrice();
		final Price newPrice = PriceFactory.getPriceWithMainChainSite();

		when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
		when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);

		when(priceAssembler.returnPriceWithDatesArrangedinSequence()).thenReturn(newPrice);
		when(priceAssembler.returnPriceWithExistingAndNewDatesMerged()).thenReturn(newPrice);

		priceMessageUpdateHandler.processPrice(priceList);

		verify(priceRepositoryImpl, times(1)).updateHierarchy(newPrice);
	}

	@Test
	public void shouldUpdateExistingPriceForExistingHierarchyType() {
		final Price existingPrice = PriceFactory.getExistingPrice();
		List<Price> priceList = getPrice();
		List<PriceHierarchy> priceHierarchies = priceList.get(0).getPriceHierarchies();
		String hierarchyType = priceHierarchies.get(0).getHierarchyType();
		final Price newPrice = PriceFactory.getPriceWithMainChainSite();

		when(priceAssembler.getNewPriceHierarchyType()).thenReturn(hierarchyType);
		when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
		when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);

		when(priceHelper.filterByHierarchyType(existingPrice, hierarchyType)).thenReturn(priceHierarchies);
		when(priceAssembler.returnPriceWithDatesArrangedinSequence()).thenReturn(newPrice);
		when(priceAssembler.returnPriceWithExistingAndNewDatesMerged()).thenReturn(newPrice);

		priceMessageUpdateHandler.processPrice(priceList);

		verify(priceRepositoryImpl, times(1)).removePriceHierarchy(anyString(), anyString());
		verify(priceRepositoryImpl, times(1)).updateHierarchy(newPrice);
	}

	private List<Price> getPrice() {
		final Price newPrice = PriceFactory.getPriceWithMainChainSite();
		final List<Price> priceList = PriceFactory.getPriceList(newPrice);
		return priceList;
	}
}

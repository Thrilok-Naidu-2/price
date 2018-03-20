package com.marksandspencer.processor.handler;

import com.marksandspencer.processor.component.PriceAssembler;
import com.marksandspencer.processor.component.PriceHelper;
import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.processor.factory.PriceFactory;
import com.marksandspencer.processor.repository.PriceRepository;
import com.marksandspencer.processor.repository.impl.PriceRepositoryImpl;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.Arrays;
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

    private List<Price> priceList = Arrays.asList(PriceFactory.getPriceListPrice());

    @Test
    @Ignore
    public void shouldSaveNewPrice() {
        final Price newPrice = PriceFactory.getPriceListPrice();
        when(priceRepository.findByProductId(anyString())).thenReturn(null);
        when(priceHelper.checkPriceIsLatest(any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(newPrice);
        priceMessageUpdateHandler.processPrice(priceList, any(), any(), any());
        verify(priceRepository, times(1)).save(newPrice);
    }

    @Test
    @Ignore
    public void shouldUpdateExistingPriceForNewHierarchyType() {
        final Price existingPrice = PriceFactory.getExistingPrice();
        final Price newPrice = PriceFactory.getPriceListPrice();

        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any())).thenReturn(true);

        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(newPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(newPrice);

        priceMessageUpdateHandler.processPrice(priceList, any(), any(), any());

        verify(priceRepositoryImpl, times(1)).updateHierarchy(newPrice);
    }

    @Test
    @Ignore
    public void shouldUpdateExistingPriceForExistingHierarchyType() {
        final Price existingPrice = PriceFactory.getExistingPrice();
        List<PriceHierarchy> priceHierarchies = priceList.get(0).getPriceHierarchies();
        final Price newPrice = PriceFactory.getPriceListPrice();

        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any())).thenReturn(true);

        when(priceHelper.filterExistingPriceByNodeId(existingPrice, newPrice)).thenReturn(priceHierarchies);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(newPrice);
        when(priceAssembler.returnPriceWithExistingAndNewDatesMerged(any(), any(), any())).thenReturn(newPrice);

        priceMessageUpdateHandler.processPrice(priceList, any(), any(), any());

        verify(priceRepositoryImpl, times(1)).removePriceHierarchy(anyString(), anyString());
        verify(priceRepositoryImpl, times(1)).updateHierarchy(newPrice);
    }
}


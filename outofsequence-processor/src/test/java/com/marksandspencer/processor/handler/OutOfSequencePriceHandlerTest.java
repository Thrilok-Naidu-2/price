package com.marksandspencer.processor.handler;

import com.marksandspencer.processor.component.PriceAssembler;
import com.marksandspencer.processor.component.PriceHelper;
import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.factory.PriceFactory;
import com.marksandspencer.processor.repository.PriceRepository;
import com.marksandspencer.processor.repository.impl.PriceRepositoryImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OutOfSequencePriceHandlerTest {

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private PriceRepositoryImpl priceRepositoryImpl;

    @Mock
    private PriceHelper priceHelper;

    @Mock
    private PriceAssembler priceAssembler;

    @InjectMocks
    private OutOfSequencePriceHandler outOfSequencePriceHandler;

    @Test
    public void shouldSaveOutOfSequencePrice() {
        final Price newPrice = PriceFactory.getOutofSequencePriceListPrice();
        final Price existingPrice = PriceFactory.buildExistingPrice();
        final Price updatedPrice = PriceFactory.getPriceListPrice();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(updatedPrice);
        outOfSequencePriceHandler.processPrice(existingPrice, newPrice, "");
        verify(priceRepositoryImpl, times(1)).updateHierarchy(updatedPrice);
    }
}


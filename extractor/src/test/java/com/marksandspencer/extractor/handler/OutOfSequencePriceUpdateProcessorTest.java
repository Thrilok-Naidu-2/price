package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
/*import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;*/
import com.marksandspencer.extractor.processor.OutOfSequencePriceProcessor;
import com.marksandspencer.extractor.processor.OutOfSequencePriceUpdateProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
/*import org.junit.Test;
import org.junit.runner.RunWith;*/
import org.mockito.InjectMocks;
import org.mockito.Mock;
/*
import org.mockito.runners.MockitoJUnitRunner;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.isA;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
*/

//@RunWith(MockitoJUnitRunner.class)
public class OutOfSequencePriceUpdateProcessorTest {
    private static final String EMPTY_STRING = "";

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private PriceRepositoryImpl priceRepositoryImpl;

    @Mock
    private PriceHelper priceHelper;

    @Mock
    private PriceAssembler priceAssembler;

    @InjectMocks
    private OutOfSequencePriceUpdateProcessor outOfSequencePriceUpdateProcessor;

    @Mock
    private OutOfSequencePriceProcessor outOfSequencePriceHandler;


   /* @Test
    public void shouldSaveOutOfSequencePrice() {
        final Price newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
        final Price existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
        final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();
        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(updatedPrice);
        outOfSequencePriceUpdateProcessor.processLatestPrices(newPrice, EMPTY_STRING, EMPTY_STRING, EMPTY_STRING);
        verify(outOfSequencePriceHandler, times(1)).processPrice(isA(Price.class), isA(Price.class), isA(String.class));

    }

    @Test
    public void shouldSaveOutOfSequencePriceThroughHelper() {
        final Price newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
        final Price existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
        final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();
        //  final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();

        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        //when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(updatedPrice);
        outOfSequencePriceUpdateProcessor.processLatestPrices(newPrice, EMPTY_STRING, EMPTY_STRING, EMPTY_STRING);
        //verify(priceRepositoryImpl, times(1)).removePriceHierarchy(isA(String.class), isA(String.class));
        verify(outOfSequencePriceHandler, times(1)).processPrice(isA(Price.class), isA(Price.class), isA(String.class));

    }*/
}


package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.processor.OutOfSequencePriceProcessor;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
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
public class OutOfSequencePriceUpdateProcessorTest {

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private PriceRepositoryImpl priceRepositoryImpl;

    @Mock
    private PriceHelper priceHelper;

    @Mock
    private PriceAssembler priceAssembler;

    @InjectMocks
    private OutOfSequencePriceProcessor outOfSequencePriceProcessor;

    @Test
    public void shouldSaveOutOfSequencePrice() {
        final Price newPrice = OutOfSequencePriceFactory.getOutofSequencePriceListPrice();
        final Price existingPrice = OutOfSequencePriceFactory.buildExistingPrice();
        final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();
      //  final Price updatedPrice = OutOfSequencePriceFactory.getPriceListPrice();

        when(priceRepository.findByProductId(anyString())).thenReturn(existingPrice);
        when(priceHelper.checkPriceIsLatest(any(), any())).thenReturn(true);
        when(priceAssembler.returnPriceWithValidDatesArrangedinSequence(any(), any())).thenReturn(updatedPrice);
        when(priceAssembler.createMergedPriceInfoList(any())).thenReturn(updatedPrice);
        outOfSequencePriceProcessor.processPrice(existingPrice, newPrice, "");
        verify(priceRepositoryImpl, times(1)).updateHierarchy(updatedPrice);
    }
}


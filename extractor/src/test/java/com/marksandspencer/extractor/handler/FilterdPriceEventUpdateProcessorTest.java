package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.factory.price.FilteredPriceEventFactory;
import com.marksandspencer.extractor.processor.FilteredPriceEventUpdateProcessor;
import com.marksandspencer.extractor.repository.impl.FilteredPriceEventsRepositoryImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class FilterdPriceEventUpdateProcessorTest {

    @Mock
    private FilteredPriceEventsRepositoryImpl filteredPriceEventsRepositoryImpl;

    @InjectMocks
    private FilteredPriceEventUpdateProcessor filteredPriceEventUpdateProcessor;


    @Test
    public void saveFilteredPriceEventsData() {
        FilteredPriceEvents filteredPriceEvents = FilteredPriceEventFactory.buildFilteredPriceEvents();
        filteredPriceEventUpdateProcessor.saveFilteredPriceEventsData(filteredPriceEvents);
        verify(filteredPriceEventsRepositoryImpl, times(1)).updateAssortmentList(filteredPriceEvents);
    }

}

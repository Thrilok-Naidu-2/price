package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProcessorUtilsTest {

    @Mock
    private MessageFilteringConfig configuration;

    @InjectMocks
    private ProcessorUtils processorUtils;

    private I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

    private static final String TOPIC_FILTERED = "I0020";

    private static final String TOPIC_UNFILTERED = "I0165";

    private static final String PRICE_LIST_FILTERED = "Z250";

    private static final String PRICE_LIST_UNFILTERED = "Z200";

    @Before
    public void setUp() {
        mockTopicToFilter(TOPIC_FILTERED);
        mockPriceListToProcess(PRICE_LIST_UNFILTERED);
    }

    @Test
    public void shouldProcessMessageWithFilteredPriceListOnNonFilteredTopic() {
        final PriceMessage message = i0020MessageAssembly.assembleDataForPriceList(PRICE_LIST_FILTERED);
        final boolean shouldProcessMessage = processorUtils.isMessageOnTopicToProcess(message, TOPIC_UNFILTERED);
        assertTrue(shouldProcessMessage);
    }

    @Test
    public void shouldProcessMessageWithNonFilteredPriceListOnNonFilteredTopic() {
        final PriceMessage message = i0020MessageAssembly.assembleDataForPriceList(PRICE_LIST_UNFILTERED);
        final boolean shouldProcessMessage = processorUtils.isMessageOnTopicToProcess(message, TOPIC_UNFILTERED);
        assertTrue(shouldProcessMessage);
    }

    @Test
    public void shouldProcessMessageWithUnfilteredPriceListOnFilteredTopic() {
        final PriceMessage message = i0020MessageAssembly.assembleDataForPriceList(PRICE_LIST_UNFILTERED);
        final boolean shouldProcessMessage = processorUtils.isMessageOnTopicToProcess(message, TOPIC_FILTERED);
        assertTrue(shouldProcessMessage);
    }

    @Test
    public void shouldNotProcessMessageWithFilteredPriceListOnFilteredTopic() {
        final PriceMessage message = i0020MessageAssembly.assembleDataForPriceList(PRICE_LIST_FILTERED);
        final boolean shouldProcessMessage = processorUtils.isMessageOnTopicToProcess(message, TOPIC_FILTERED);
        assertFalse(shouldProcessMessage);
    }

    private void mockTopicToFilter(final String topic) {
        final List<String> topicsToFilter = Arrays.asList(topic);
        when(configuration.getFilteredTopics()).thenReturn(topicsToFilter);
    }

    private void mockPriceListToProcess(final String priceList) {
        final List<String> priceListsToProcess = Arrays.asList(priceList);
        when(configuration.getAllowedPriceLists()).thenReturn(priceListsToProcess);
    }

}

package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProcessorUtilsTest {

    @Mock
    private MessageFilteringConfig configuration;

    @InjectMocks
    private ProcessorUtils processorUtils;

    private I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

    private static final String OTHER_RANDOM_PRICE_LIST = "Z250";

    private static final String PRICE_LIST_EXCLUDED = "Z200";

    @BeforeEach
    public void setUp() {
        mockPriceListToExclude(PRICE_LIST_EXCLUDED);
    }

    @Test
    public void shouldNotProcessExcludedPriceLists() {
        final PriceMessage message = i0020MessageAssembly.assembleDataForPriceList(PRICE_LIST_EXCLUDED);
        final boolean shouldProcessMessage = processorUtils.isPriceListToExclude(message);
        assertFalse(shouldProcessMessage);
    }

    @Test
    public void shouldProcessOtherRandomPriceLists() {
        final PriceMessage message = i0020MessageAssembly.assembleDataForPriceList(OTHER_RANDOM_PRICE_LIST);
        final boolean shouldProcessMessage = processorUtils.isPriceListToExclude(message);
        assertTrue(shouldProcessMessage);
    }

    private void mockPriceListToExclude(final String topic) {
        final List<String> priceListsToExclude = Arrays.asList(topic);
        when(configuration.getExcludedPriceLists()).thenReturn(priceListsToExclude);
    }

}

package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.factory.messages.assembler.json.I2789MessageAssembly;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProcessorUtilsJsonTest {

    @Mock
    private MessageFilteringConfig configuration;

    @InjectMocks
    private ProcessorUtils processorUtils;

    private I2789MessageAssembly i2789MessageAssembly = new I2789MessageAssembly();

    private static final String OTHER_RANDOM_PRICE_LIST = "Z250";

    private static final String PRICE_LIST_EXCLUDED = "Z200";

    @Before
    public void setUp() {
        mockPriceListToExclude(PRICE_LIST_EXCLUDED);
    }

    @Test
    public void shouldNotProcessExcludedPriceLists() {
        final I2789Message message = i2789MessageAssembly.assembleDataForPriceList(PRICE_LIST_EXCLUDED);
        final boolean shouldProcessMessage = processorUtils.isPriceListToExclude(message);
        assertFalse(shouldProcessMessage);
    }

    @Test
    public void shouldProcessOtherRandomPriceLists() {
        final BasePriceMessage basePriceMessage = i2789MessageAssembly.assembleDataForPriceList(OTHER_RANDOM_PRICE_LIST);
        final boolean shouldProcessMessage = processorUtils.isPriceListToExclude(basePriceMessage);
        assertTrue(shouldProcessMessage);
    }

    private void mockPriceListToExclude(final String topic) {
        final List<String> priceListsToExclude = Arrays.asList(topic);
        when(configuration.getExcludedPriceLists()).thenReturn(priceListsToExclude);
    }

}

package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.configuration.MessageFilteringConfig;
import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.domain.kafka.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProcessorUtilsTest {

    public static final String SINGLE = "Single";

    @Mock
    private MessageFilteringConfig configuration;

    @InjectMocks
    private ProcessorUtils processorUtils;

    private static final String NEWLY_ADDED_NODEID = "11";

    private static final String PRICE_LIST_EXCLUDED = "1000";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Test
    public void shouldNotProcessExcludedPriceLists() {
        mockPriceListToExclude(PRICE_LIST_EXCLUDED);
        PriceHierarchy filteredPriceHierarchy = PriceFactory.getPriceHierarchy(PriceEnums.Level.ORGANISATION, "1000", PriceEnums.ConditionType.RETAIL, PriceEnums.ConditionTypeSap.VKP0, true, false, SINGLE, PriceFactory.CREATED_TIMESTAMP);
        final boolean shouldProcessMessage = processorUtils.isPriceListNotToExclude(filteredPriceHierarchy.getNodeId());
        logger.info("shouldProcessMEssage" + shouldProcessMessage);
        assertFalse(shouldProcessMessage);
    }

    @Test
    public void shouldProcessOtherRandomPriceLists() {
        mockPriceListToExclude(PRICE_LIST_EXCLUDED);
        PriceHierarchy filteredPriceHierarchy = PriceFactory.getPriceHierarchy(PriceEnums.Level.PRICELIST, "01", PriceEnums.ConditionType.RETAIL, PriceEnums.ConditionTypeSap.VKP0, true, false, SINGLE, PriceFactory.CREATED_TIMESTAMP);
        final boolean shouldProcessMessage = processorUtils.isPriceListNotToExclude(filteredPriceHierarchy.getNodeId());
        assertTrue(shouldProcessMessage);
    }

    private void mockPriceListToExclude(final String topic) {
        final List<String> priceListsToExclude = Arrays.asList(topic);
        when(configuration.getExcludedPriceLists()).thenReturn(priceListsToExclude);
    }

    @Test
    public void testGetLastUpdatedNodeIdFromUpdatedFields() {
        String lastUpdatedNodeId = processorUtils.getLastUpdatedNodeIdFromUpdatedFields(PriceFactory.getDocument());
        assertEquals(PRICE_LIST_EXCLUDED, lastUpdatedNodeId);

    }

    @Test
    public void testGetLastUpdatedNodeIdForNewNodeId() {
        String lastUpdatedNodeId = processorUtils.getLastUpdatedNodeIdFromUpdatedFields(PriceFactory.getDocumentForNewNodeId());
        assertEquals(NEWLY_ADDED_NODEID, lastUpdatedNodeId);

    }

}

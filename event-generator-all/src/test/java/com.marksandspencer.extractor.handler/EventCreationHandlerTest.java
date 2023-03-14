package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.domain.event.PriceEvent;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.processor.ProcessorUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@DirtiesContext
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {"kafka.nodeId=1000", "kafka.level = ORGANISATION"})
public class EventCreationHandlerTest {

    private static RawPriceEvent RAW_PRICE_EVENT = new RawPriceEvent();

    private static RawPriceEvent RAW_PRICE_EVENT_FOR_UPDATE = new RawPriceEvent();

    private static RawPriceEvent RAW_PRICE_EVENT_WITHOUT_PRICEINFO = new RawPriceEvent();

    private static RawPriceEvent RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES = new RawPriceEvent();

    private static RawPriceEvent RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES_NO_IDOC = new RawPriceEvent();

    private static final PriceEvent PRICE_EVENT = PriceFactory.buildPriceEvent();

    private static final String DEFAULT_PRODUCT_ID = "000000000060194916";

    public static final String IDOC_NO = "0000001973424154";

    public static final String NODE_ID = "1000";

    private static final String ID = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final ApplicationConfig applicationConfig = mock(ApplicationConfig.class);

    private final ProcessorUtils processorUtils = mock(ProcessorUtils.class);

    @InjectMocks
    private final EventCreationHandler eventCreationHandler = new EventCreationHandler(kafkaMessageSender, processorUtils);

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String DATA = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private static final String OPERATION_TYPE = "replace";

    @Value("${kafka.nodeId}")
    private String nodeId;

    @BeforeEach
    public void setUp() {
        when(processorUtils.isPriceListNotToExclude(any())).thenReturn(true);
        when(processorUtils.getLastUpdatedNodeIdFromUpdatedFields(any())).thenReturn(NODE_ID);
        RAW_PRICE_EVENT = PriceFactory.buildRawPriceEvent(PriceEnums.ConditionType.RETAIL, PriceEnums.ConditionTypeSap.VKP0, true, false);
        RAW_PRICE_EVENT_FOR_UPDATE = PriceFactory.buildRawPriceEventForUpdate(PriceEnums.ConditionType.RETAIL, PriceEnums.ConditionTypeSap.VKP0, true, false);
        RAW_PRICE_EVENT_WITHOUT_PRICEINFO = PriceFactory.buildRawPriceEvent(PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKA0, false, true);
        RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES = PriceFactory.buildRawPriceEventWithMultipleCurrencies(PriceEnums.ConditionType.RETAIL, PriceEnums.ConditionTypeSap.VKP0, true, false);
        RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES_NO_IDOC = PriceFactory.buildRawPriceEventWithMultipleCurrenciesWithoutIdoc(PriceEnums.ConditionType.RETAIL, PriceEnums.ConditionTypeSap.VKP0, true, false);

    }


    @Test
    public void testIfPriceEventIsBuiltFromRawEvent() throws Exception {
        eventCreationHandler.process(RAW_PRICE_EVENT);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testIfPriceEventIsBuiltFromRawEventForUpdate() throws Exception {
        when(applicationConfig.isIncludeFullDocOnUpdate()).thenReturn(true);
        when(applicationConfig.isMongoEventFlowEnabled()).thenReturn(true);
        eventCreationHandler.process(RAW_PRICE_EVENT_FOR_UPDATE);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testIfIdocIsSetWhenOnlyDeactTprsExist() throws Exception {
        final List<PriceEvent> priceEvents = eventCreationHandler.buildEvents(RAW_PRICE_EVENT_WITHOUT_PRICEINFO);
        PriceEvent priceEvent = priceEvents.get(0);
        assertEquals(ID + "-" + NODE_ID, priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(DEFAULT_PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals(IDOC_NO, priceEvent.getIdoc());
    }

    @Test
    public void testIfEventAttributesAreValid() throws Exception {
        logger.info("rawpriceevent " + RAW_PRICE_EVENT);
        logger.info("rawpriceevent " + RAW_PRICE_EVENT.toString());
        final List<PriceEvent> priceEvents = eventCreationHandler.buildEvents(RAW_PRICE_EVENT);
        PriceEvent priceEvent = priceEvents.get(0);
        assertEquals(ID + "-" + NODE_ID, priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(DEFAULT_PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals(IDOC_NO, priceEvent.getIdoc());
    }

    @Test
    public void testIfEventAttributesAreValidForMultipleCurrencies() throws Exception {
        logger.info("rawpriceevent " + RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES.toString());
        final List<PriceEvent> priceEvents = eventCreationHandler.buildEvents(RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES);
        PriceEvent priceEvent = priceEvents.get(0);
        assertEquals(ID + "-" + NODE_ID, priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(DEFAULT_PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals(IDOC_NO, priceEvent.getIdoc());
    }

    @Test
    public void testIfNoIdocIsSetWhenNoneOfTheCurrencyMatches() throws Exception {
        logger.info("rawpriceevent " + RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES_NO_IDOC.toString());
        final List<PriceEvent> priceEvents = eventCreationHandler.buildEvents(RAW_PRICE_EVENT_WITH_MULTIPLE_CURRENCIES_NO_IDOC);
        PriceEvent priceEvent = priceEvents.get(0);
        assertEquals(ID + "-" + NODE_ID, priceEvent.getId());
        assertNotNull(priceEvent.getData());
        assertEquals(DEFAULT_PRODUCT_ID, priceEvent.getData().getProductId());
        assertEquals("", priceEvent.getIdoc());
    }

}

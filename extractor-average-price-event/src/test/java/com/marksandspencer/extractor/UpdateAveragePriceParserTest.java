package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.CacheFactory;
import com.marksandspencer.extractor.factory.PriceFactory;
import com.marksandspencer.extractor.processor.AveragePriceProcessor;
import com.marksandspencer.extractor.parser.UpdateAveragePriceMessageParser;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.service.PriceServiceImpl;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UpdateAveragePriceParserTest {

    public static final String START_OF_2018_STRING = "20180101";

    public static final LocalDate START_OF_2018 = DateUtils.parseStringIntoLocalDate(START_OF_2018_STRING);

    public static final String VALID_TO_STRING = "99991231";

    public static final LocalDate VALID_TO = DateUtils.parseStringIntoLocalDate(VALID_TO_STRING);

    public static final String AVERAGE_AMOUNT = "2.50";

    private static LocalDate validFrom = DateUtils.parseStringIntoLocalDate(START_OF_2018_STRING);

    private static LocalDate validTo = VALID_TO;

    private static String amount = "23";

    private static String averageAmount = AVERAGE_AMOUNT;

    private static PriceEnums.ConditionType priceTypeCondition = PriceEnums.ConditionType.RETAIL;

    private static int unitQty = Integer.parseInt("1");

    private static boolean markdownIndicator;

    private static PriceEnums.ConditionTypeSap conditionTypeSap = PriceEnums.ConditionTypeSap.VKP0;

    private static String promotion;

    private static final String I0016_IDOC_NUMBER = "0000001972125820";

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private CacheLoader cacheLoader;

    @Mock
    private AveragePriceProcessor averagePriceProcessor;

    @Mock
    private PriceServiceImpl priceServiceImpl;

    @Value("${spring.data.mongodb.collectionName}")
    private String priceCollectionName;

    @InjectMocks
    UpdateAveragePriceMessageParser updateEventMessageParser;

    AveragePriceUpdateEventMessage averagePriceUpdateEventMessage = buildAveragePriceUpdateEventMessage();

    Price price = PriceFactory.buildPricedataEa("0001");

    private AveragePriceUpdateEventMessage buildAveragePriceUpdateEventMessage() {
        AveragePriceUpdateEventMessage averagePriceUpdateEventMessage = new  AveragePriceUpdateEventMessage();
        List<EventMessage> eventMessages = new ArrayList<>();
        eventMessages.add(new EventMessage("000000000000000001", "cw", "0000001972125820"));
        averagePriceUpdateEventMessage.setEventMessages(eventMessages);
        return averagePriceUpdateEventMessage;
    }

    @Test
    public void shouldParseAndSaveEventMessage() {
        when(priceServiceImpl.getPrice("000000000000000001")).thenReturn(price);
        when(cacheLoader.getBuomValuesCacheList()).thenReturn(CacheFactory.createBuomValuesCache());
        updateEventMessageParser.updatePriceRepo(Instant.now(), averagePriceUpdateEventMessage.getEventMessages().get(0) );
        assertEquals(I0016_IDOC_NUMBER, price.getI0016IdocNumber());
        assertEquals(PriceEnums.UnitOfPrice.KGM, price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice());
        assertEquals(true, price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive());
        assertEquals("23.00", price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount());
        assertEquals(price.getCreatedTimeStamp(), price.getPriceHierarchies().get(0).getLastUpdated());
    }

    @Test
    public void shouldThrowNullPointerException() {
        when(priceServiceImpl.getPrice("000000000000000004")).thenReturn(price);
        when(cacheLoader.getBuomValuesCacheList()).thenReturn(CacheFactory.createBuomValuesCache());
        averagePriceUpdateEventMessage.getEventMessages().get(0).setKey("000000000000000004");
        EventMessage averagePriceUpdateEventMessages = averagePriceUpdateEventMessage.getEventMessages().get(0);
        Instant instant = Instant.now();
        Assertions.assertThrows(NullPointerException.class, () -> {
            updateEventMessageParser.updatePriceRepo(instant, averagePriceUpdateEventMessages);
        });
    }

}

package com.marksandspencer.extractor;


import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;
import com.marksandspencer.extractor.domain.kafka.EventMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.RetailPrice;
import com.marksandspencer.extractor.parser.UpdateAveragePriceMessageParser;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.service.PriceServiceImpl;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.BumValuesCache;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UpdateAveragePriceParserTest {

    public static final String START_OF_2018_STRING = "20180101";

    public static final LocalDate START_OF_2018 = DateUtils.parseStringIntoLocalDate(START_OF_2018_STRING);

    public static final String VALID_TO_STRING = "99991231";

    public static final LocalDate VALID_TO = DateUtils.parseStringIntoLocalDate(VALID_TO_STRING);

    public static final String AVERAGE_AMOUNT = "2.50";

    private static LocalDate validFrom = DateUtils.parseStringIntoLocalDate(START_OF_2018_STRING);;

    private static LocalDate validTo = VALID_TO;

    private static String amount = "23";

    private static String averageAmount = AVERAGE_AMOUNT;

    private static PriceEnums.ConditionType priceTypeCondition = PriceEnums.ConditionType.RETAIL;

    private static int unitQty = Integer.parseInt("1");

    private static boolean markdownIndicator;

    private static PriceEnums.ConditionTypeSap conditionTypeSap = PriceEnums.ConditionTypeSap.VKP0;

    private static String promotion;

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private CacheLoader cacheLoader;

    @Mock
    private PriceServiceImpl priceServiceImpl;

    @Value("${spring.data.mongodb.collectionName}")
    private String priceCollectionName;

    @InjectMocks
    UpdateAveragePriceMessageParser updateEventMessageParser;

    AveragePriceUpdateEventMessage averagePriceUpdateEventMessage = buildAveragePriceUpdateEventMessage();

    RetailPrice price = buildPricedataEA("0001");

    private AveragePriceUpdateEventMessage buildAveragePriceUpdateEventMessage() {
        AveragePriceUpdateEventMessage averagePriceUpdateEventMessage = new  AveragePriceUpdateEventMessage();
        List<EventMessage> eventMessages = new ArrayList<>();
        eventMessages.add(new EventMessage("0001","cw"));
        averagePriceUpdateEventMessage.setEventMessages(eventMessages);
        return averagePriceUpdateEventMessage;
    }

    @Test
    public void shouldParseAndSaveEventMessage() {
        when(priceServiceImpl.getPrice("0001")).thenReturn(price);
        List<BumValuesCache> buomList = new ArrayList<>();
        BumValuesCache bumValuesCache = new BumValuesCache();
        bumValuesCache.setId("0001");
        bumValuesCache.setValue("1");
        bumValuesCache.setValue2("2");
        bumValuesCache.setValue3("KGM");
        buomList.add(bumValuesCache);
        when(cacheLoader.getBumValuesCacheList()).thenReturn(buomList);
        updateEventMessageParser.updatePriceRepo(Instant.now(), averagePriceUpdateEventMessage.getEventMessages().get(0) );
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getUnitOfPrice(), PriceEnums.UnitOfPrice.KGM);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).isActive(), true);
        assertEquals(price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getMergedPriceInfoList().get(0).getAverageAmount(), "46.00");
    }

    public static RetailPrice buildPricedataEA(String productId ) {
        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency("EU");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEA = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true, Arrays.asList(priceByCurrency));
        price.setPriceHierarchies(Arrays.asList(buildPriceHierarchy(priceByUnitOfPriceKgm, priceByUnitOfPriceEA)));
        return price;
    }

    public static Price buildPricedataLTR(String productId ) {
        final Price price = new RetailPrice();
        price.setProductId(productId);
        PriceByCurrency priceByCurrency = buildPriceByCurrency("EU");
        final PriceByUnitOfPrice priceByUnitOfPriceKgm = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false, Arrays.asList(priceByCurrency));
        final PriceByUnitOfPrice priceByUnitOfPriceEA = buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.LTR, true, Arrays.asList(priceByCurrency));
        price.setPriceHierarchies(Arrays.asList(buildPriceHierarchy(priceByUnitOfPriceKgm, priceByUnitOfPriceEA)));
        return price;
    }

    public static PriceHierarchy buildPriceHierarchy(final PriceByUnitOfPrice... pricesByUnitOfPrice) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId("1000");
        priceHierarchy.setLevel(PriceEnums.Level.ORGANISATION);
        priceHierarchy.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
        return priceHierarchy;
    }

    public static PriceByUnitOfPrice buildPriceByUnitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice, final boolean active, final List<PriceByCurrency> priceByCurrencyList) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setUnitOfPrice(unitOfPrice);
        priceByUnitOfPrice.setActive(active);
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        return priceByUnitOfPrice;
    }

    public static PriceByCurrency buildPriceByCurrency(final String currency) {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setCurrency(currency);
        priceByCurrency.setVkp0PriceInfoList(Arrays.asList(build()));
        priceByCurrency.setVka0PriceInfoList(Arrays.asList(build()));
        priceByCurrency.setMergedPriceInfoList(Arrays.asList(build()));
        return priceByCurrency;
    }

    public static PriceInfo build() {
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setValidFrom(validFrom);
        priceInfo.setValidTo(validTo);
        priceInfo.setConditionType(priceTypeCondition);
        priceInfo.setAmount(amount);
        priceInfo.setUnitQty(unitQty);
        priceInfo.setMarkdownIndicator(markdownIndicator);
        priceInfo.setConditionTypeSap(conditionTypeSap);
        priceInfo.setPromotion(promotion);
        priceInfo.setAverageAmount(averageAmount);
        return priceInfo;
    }

}

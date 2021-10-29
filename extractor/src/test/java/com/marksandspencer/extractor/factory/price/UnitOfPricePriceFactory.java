package com.marksandspencer.extractor.factory.price;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.factory.PriceByCurrencyFactory;
import com.marksandspencer.extractor.factory.PriceByUnitOfPriceFactory;
import com.marksandspencer.extractor.factory.PriceHierarchyFactory;
import com.marksandspencer.extractor.factory.PriceInfoBuilder;
import com.marksandspencer.extractor.factory.PriceValues;

import java.time.Instant;

public class UnitOfPricePriceFactory extends AbstractPriceFactory {

    public static Price buildPriceWithUom(final PriceEnums.UnitOfPrice uom, final boolean active, Instant createdTimestamp, final String articleNumber) {


        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(createdTimestamp).build());

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, createdTimestamp, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(uom, active,
                        priceByCurrency
                )
        );

        return buildPrice(createdTimestamp, articleNumber, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildPriceWithUomForCatchweightProduct(final PriceEnums.UnitOfPrice uom, final boolean active, Instant createdTimestamp, final String articleNumber) {


        final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(createdTimestamp).averageAmount(PriceValues.AVERAGE_AMOUNT1).buildForCatchweightProduct());

        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, createdTimestamp, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(uom, active,
                        priceByCurrency
                )
        );

        return buildPrice(createdTimestamp, articleNumber, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);

    }

    public static Price buildPriceWithEaAndKgmUoms() {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().averageAmount(PriceValues.AVERAGE_AMOUNT_ROUNDED).buildForCatchweightProduct())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, false,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().build())
                )
        );
        return buildPrice(PriceValues.CREATED_TIMESTAMP_START_OF_2018, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price buildPriceForSequenceEaThenKgmUoms(Instant timestampOfFirstMessage, Instant timestampOfSecondMessage) {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, timestampOfSecondMessage, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(timestampOfSecondMessage).build())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, false,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(timestampOfFirstMessage).build())
                )
        );
        return buildPrice(timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER1, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price buildPriceForSequenceKgmThenEaUoms(Instant timestampOfFirstMessage, Instant timestampOfSecondMessage) {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, timestampOfSecondMessage, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(timestampOfFirstMessage).build())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(timestampOfSecondMessage).build())
                )
        );
        return buildPrice(timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER1, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price buildPriceForSequenceKgmThenEaUomsForCatchweightArticle(Instant timestampOfFirstMessage, Instant timestampOfSecondMessage, String article) {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, timestampOfSecondMessage, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().averageAmount(PriceValues.AVERAGE_AMOUNT1).lastUpdated(timestampOfFirstMessage).buildForCatchweightProduct())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, false,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(timestampOfSecondMessage).build())
                )
        );
        return buildPrice(timestampOfSecondMessage, article, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price buildPriceForSequenceEaThenKgmUomsForModifiedCatchweightArticle(Instant timestampOfFirstMessage, Instant timestampOfSecondMessage, String article) {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, timestampOfSecondMessage, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().averageAmount(PriceValues.AVERAGE_AMOUNT1).lastUpdated(timestampOfSecondMessage).buildForCatchweightProduct())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, false,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(timestampOfFirstMessage).build())
                )
        );
        return buildPrice(timestampOfSecondMessage, article, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

    public static Price buildPriceForSequenceKgmThenEaUomsForNonCatchweightArticle(Instant timestampOfFirstMessage, Instant timestampOfSecondMessage) {
        final PriceHierarchy priceHierarchy = PriceHierarchyFactory.buildPriceHierarchy(PriceValues.NODE_ID_ORGANISATION, timestampOfSecondMessage, PriceEnums.Level.ORGANISATION,
                PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().averageAmount(PriceValues.AVERAGE_AMOUNT1).lastUpdated(timestampOfFirstMessage).buildForCatchweightProduct())
                ), PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true,
                        PriceByCurrencyFactory.buildPriceByCurrency(new PriceInfoBuilder().lastUpdated(timestampOfSecondMessage).build())
                )
        );
        return buildPrice(timestampOfSecondMessage, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT, PriceValues.NODE_ID_ORGANISATION, priceHierarchy);
    }

}

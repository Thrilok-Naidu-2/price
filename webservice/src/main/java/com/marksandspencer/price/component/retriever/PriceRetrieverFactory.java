package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.domain.PriceEnums;
import org.springframework.stereotype.Component;

@Component
public class PriceRetrieverFactory {

    public PriceRetriever getPriceRetriever(final PriceEnums.Level level) {
        switch (level) {
            case STORE:
                return new StorePriceRetriever();
            case PRICELIST:
                return new PriceListPriceRetriever();
            case ORGANISATION:
                return new OrganisationPriceRetriever();
            default:
                throw new RuntimeException("Price retriever for level " + level + " not found.");
        }
    }

    public PriceRetriever getParentLevelPriceRetriever(final PriceEnums.Level level) {
        final PriceEnums.Level parentLevel = getParentLevel(level);
        return getPriceRetriever(parentLevel);
    }

    private PriceEnums.Level getParentLevel(final PriceEnums.Level level) {
        switch (level) {
            case STORE:
                return PriceEnums.Level.PRICELIST;
            case PRICELIST:
                return PriceEnums.Level.ORGANISATION;
            default:
                throw new RuntimeException("No parent hierarchy level price retriever available for level: " + level);
        }
    }

}

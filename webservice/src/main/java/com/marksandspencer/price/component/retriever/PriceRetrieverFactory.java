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

}

package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import org.springframework.stereotype.Component;

@Component
public class PriceRetrieverFactory {

    private PriceRepository repository;

    private WholesalePriceRepository wholesalePriceRepository;

    private PriceHelper priceHelper;

    public PriceRetrieverFactory(final PriceRepository repository, final  WholesalePriceRepository wholesalePriceRepository, final PriceHelper priceHelper) {
        this.repository = repository;
        this.wholesalePriceRepository = wholesalePriceRepository;
        this.priceHelper = priceHelper;
    }

    public PriceRetriever getPriceRetriever(final PriceEnums.Level level, final boolean shouldGetParentHierarchyPrices) {
        switch (level) {
            case STORE:
                return new StorePriceRetriever(repository, wholesalePriceRepository, priceHelper, this, shouldGetParentHierarchyPrices);
            case PRICELIST:
                return new PriceListPriceRetriever(repository, wholesalePriceRepository, priceHelper, this, shouldGetParentHierarchyPrices);
            case ORGANISATION:
                return new OrganisationPriceRetriever(repository, wholesalePriceRepository, priceHelper, this, shouldGetParentHierarchyPrices);
            default:
                throw new RuntimeException("NewPrice retriever for unrecongised level " + level + " not found.");
        }
    }

    public PriceRetriever getParentLevelPriceRetriever(final PriceEnums.Level level) {
        final PriceEnums.Level parentLevel = getParentLevel(level);
        return parentLevel == null ? null : getPriceRetriever(parentLevel, true);
    }

    private PriceEnums.Level getParentLevel(final PriceEnums.Level level) {
        switch (level) {
            case STORE:
                return PriceEnums.Level.PRICELIST;
            case PRICELIST:
                return PriceEnums.Level.ORGANISATION;
            case ORGANISATION:
                return null;
            default:
                throw new RuntimeException("No parent hierarchy level price retriever available for unrecognised level: " + level);
        }
    }

}

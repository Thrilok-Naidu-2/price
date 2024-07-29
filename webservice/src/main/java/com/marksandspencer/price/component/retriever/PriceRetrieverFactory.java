package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.exception.PriceRuntimeWebserviceException;
import com.marksandspencer.price.repository.PriceListFilterByDateRepository;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import org.springframework.stereotype.Component;

@Component
public class PriceRetrieverFactory {

    private PriceRepository repository;

    private final PriceListFilterByDateRepository priceListFilterByDateRepo;

    private WholesalePriceRepository wholesalePriceRepository;

    private PriceHelper priceHelper;

    public PriceRetrieverFactory(final PriceRepository repository, final  WholesalePriceRepository wholesalePriceRepository, final PriceHelper priceHelper, final PriceListFilterByDateRepository priceListFilterByDateRepo) {
        this.repository = repository;
        this.wholesalePriceRepository = wholesalePriceRepository;
        this.priceHelper = priceHelper;
        this.priceListFilterByDateRepo = priceListFilterByDateRepo;
    }

    public PriceRetriever getPriceRetriever(final PriceEnums.Level level, final boolean shouldGetParentHierarchyPrices) {
        switch (level) {
            case STORE:
                return new StorePriceRetriever(repository, wholesalePriceRepository, priceHelper, this, shouldGetParentHierarchyPrices, priceListFilterByDateRepo);
            case PRICELIST:
                return new PriceListPriceRetriever(repository, wholesalePriceRepository, priceHelper, this, shouldGetParentHierarchyPrices, priceListFilterByDateRepo);
            case ORGANISATION:
                return new OrganisationPriceRetriever(repository, wholesalePriceRepository, priceHelper, this, shouldGetParentHierarchyPrices, priceListFilterByDateRepo);
            default:
                throw new PriceRuntimeWebserviceException("Price retriever for unrecongised level " + level + " not found.");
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
                throw new PriceRuntimeWebserviceException("No parent hierarchy level price retriever available for unrecognised level: " + level);
        }
    }

}

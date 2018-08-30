package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;

import java.time.Instant;
import java.util.List;


import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;

public interface PriceRepositoryDistinct {

    List<PriceQueryResultSet> findIntegrityDataBetweenDates(Instant dateFrom, Instant dateTo);

    default Aggregation getAggregation(Instant dateFrom, Instant dateTo) {

        Aggregation agg = newAggregation(
                unwind("$priceHierarchies"),
                unwind("$priceHierarchies.priceByUnitOfPriceList"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency"),
                unwind("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList"),
                match(Criteria.where("priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated").gte(dateFrom).lt(dateTo)),
                project().and("$productId").as("productId")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.idocNumber").as("idocNumber")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated").as("lastUpdated")
                        .and("$priceHierarchies.nodeId").as("nodeId")
                        .and("$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.conditionTypeSap").as("conditionTypeSap")
                        .and("$priceHierarchies.priceByUnitOfPriceList.unitOfPrice").as("unitOfPrice")
        );
        return agg;
    }
}

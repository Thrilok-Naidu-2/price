package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WholesalePriceRepository extends PagingAndSortingRepository<WholesalePrice, String>, MongoRepository<WholesalePrice, String> {

    // This fields part of the query works for local Mongo but not Azure. Use it in console for example of wanted results.
    //, fields = "{priceHierarchies : { $elemMatch : { hierarchyType : ?1 } } }")
    // This query will return a price object that matches the ID and contains a hierarchyType of the given parameter.
    // However we want it to return only the price lists that match the hierarchy.
    // Azure has no support for this type of query and therefore we must do it in Java 8 for now.

    @Query(value = "{ productId : { $eq: ?0 }, priceHierarchies : { $elemMatch : { nodeId : ?1 } } }")
    WholesalePrice findByProductIdAndNodeId(String productId, String nodeId);

    @Query("{ productId : { $in: ?0 }, priceHierarchies : { $elemMatch : { nodeId : ?1 } } }")
    List<WholesalePrice> findByProductIdsAndNodeId(List<String> productIds, String nodeId);

}


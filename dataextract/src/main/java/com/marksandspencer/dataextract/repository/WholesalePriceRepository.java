package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.WholesalePrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface WholesalePriceRepository extends MongoRepository<WholesalePrice, String> {

    @Query(value =
            "{ $or:["
                    + "{$and:["
                        + "{priceHierarchies : {$elemMatch : {level : \'ORGANISATION\'}}}, "
                        + "{priceHierarchies : {$elemMatch : {nodeId : ?0,  priceByUnitOfPriceList : {$elemMatch : { priceByCurrency : {$elemMatch : {mergedPriceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}}}}}"
                    + "]},"
                    + "{$and:["
                        + "{priceHierarchies : {$elemMatch : {level : \'PRICELIST\'}}}, "
                        + "{priceHierarchies : {$elemMatch : {nodeId : ?1,  priceByUnitOfPriceList : {$elemMatch : { priceByCurrency : {$elemMatch : {mergedPriceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}}}}}"
                    + "]},"
                    + "{$and:["
                        + "{priceHierarchies : {$elemMatch : {level : \'STORE\'}}}, "
                        + "{priceHierarchies : {$elemMatch : {nodeId : {$in :  ?3 },  priceByUnitOfPriceList : {$elemMatch : { priceByCurrency : {$elemMatch : {mergedPriceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}}}}}"
                    + "]}"
                    + "]}", count = true)
    long count(String nodeId, String level, Date date, List<String> stores);

    @Query(value =
            "{ $or:["
                    + "{$and:["
                        + "{priceHierarchies : {$elemMatch : {level : \'ORGANISATION\'}}}, "
                        + "{priceHierarchies : {$elemMatch : {nodeId : ?0,  priceByUnitOfPriceList : {$elemMatch : { priceByCurrency : {$elemMatch : {mergedPriceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}}}}}"
                    + "]},"
                    + "{$and:["
                        + "{priceHierarchies : {$elemMatch : {level : \'PRICELIST\'}}}, "
                        + "{priceHierarchies : {$elemMatch : {nodeId : ?1,  priceByUnitOfPriceList : {$elemMatch : { priceByCurrency : {$elemMatch : {mergedPriceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}}}}}"
                    + "]},"
                    + "{$and:["
                        + "{priceHierarchies : {$elemMatch : {level : \'STORE\'}}}, "
                        + "{priceHierarchies : {$elemMatch : {nodeId : {$in :  ?3 },  priceByUnitOfPriceList : {$elemMatch : { priceByCurrency : {$elemMatch : {mergedPriceInfoList : { $elemMatch : { validTo : {$gt :  ?2 } } }}}}}}}}"
                    + "]}"
            + "]}")
    Page<WholesalePrice> findPriceBySalesOrgAndPriceListForDate(String nodeId, String level, Date date, List<String> stores, Pageable pageable);
}

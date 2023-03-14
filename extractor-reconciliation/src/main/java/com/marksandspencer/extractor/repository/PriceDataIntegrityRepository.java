package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface PriceDataIntegrityRepository extends MongoRepository<PriceReconciliationData, String> {

    PriceReconciliationData findByIdocNumber(String idocNumber);

    @Query("{lastUpdatedEs : {$lt : ?0} }")
    List<PriceReconciliationData> findByLastUpdatedEsLessThan(Instant lastUpdatedEs);
}

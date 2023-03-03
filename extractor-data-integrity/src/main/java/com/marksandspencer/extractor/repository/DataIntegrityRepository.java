package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


/**
 * This class is the list of mongo queries that return DataIntegrityResult objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface DataIntegrityRepository extends MongoRepository<DataIntegrityResult, String> {

    DataIntegrityResult findBySourceTransactionId(String sourceTransactionId);

    @Query("{lastUpdatedSource : {$lt : ?0} }")
    List<DataIntegrityResult> findByLastUpdatedSourceLessThan(Instant lastUpdatedSource);

    @Query("{lastUpdated : {$lt : ?0} }")
    List<DataIntegrityResult> findByLastUpdatedLessThan(Instant lastUpdated);

}

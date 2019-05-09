package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PriceDataIntegrityRepository extends MongoRepository<PriceReconciliationData, String> {
    PriceReconciliationData findByIdocNumber(String idocNumber);
}

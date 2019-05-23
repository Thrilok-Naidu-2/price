package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.price.PriceReconciliationData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface PriceReconRepository extends MongoRepository<PriceReconciliationData, String>, PriceReconDistinct {

}


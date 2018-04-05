package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OutOfSequenceOffsetRepository extends MongoRepository<OutOfSequenceOffset, String> {


}

package com.marksandspencer.processor.repository;

import com.marksandspencer.processor.domain.persistence.OutOfSequenceOffset;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OutOfSequenceOffsetRepository extends MongoRepository<OutOfSequenceOffset, String> {


}

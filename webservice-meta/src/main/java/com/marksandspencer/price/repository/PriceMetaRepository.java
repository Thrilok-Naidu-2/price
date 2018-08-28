package com.marksandspencer.price.repository;


import com.marksandspencer.price.domain.DataIntegrityResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;


@Repository
public interface PriceMetaRepository extends MongoRepository<DataIntegrityResult, String> {

    Long countByInterfaceType(String interfaceType);

    DataIntegrityResult findByStartTimeAndEndTime(Instant startTime, Instant endTime);

}

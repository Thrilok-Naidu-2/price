package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.price.FilteredPriceEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


@Repository
public interface FilteredPriceEventsRepository extends MongoRepository<FilteredPriceEvent, String>, FilteredPriceEventsDistinct {

    @Query("{lastUpdatedEs : {$lt : ?0} }")
    List<FilteredPriceEvent> findByLastUpdatedEsLessThan(Instant lastUpdatedEs);

}


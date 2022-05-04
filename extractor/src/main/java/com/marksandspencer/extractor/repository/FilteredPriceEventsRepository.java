package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.domain.persistence.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface FilteredPriceEventsRepository extends MongoRepository<FilteredPriceEvents, String> {

	FilteredPriceEvents findByIdocNumber(String idocNumber);


}

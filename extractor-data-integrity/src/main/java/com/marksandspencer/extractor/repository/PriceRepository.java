package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.Price;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;


@Repository
public interface PriceRepository extends MongoRepository<Price, String> , PriceRepositoryDistinct {

    List<Price> findPriceByCreatedTimeStampBetween(Instant startTime, Instant endTime);

}

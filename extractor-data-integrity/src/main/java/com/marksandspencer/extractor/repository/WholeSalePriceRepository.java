package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.WholeSalePrice;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface WholeSalePriceRepository  extends MongoRepository<WholeSalePrice, String> , WholeSalePriceRepositoryDistinct {
    List<PriceQueryResultSet> findPriceByCreatedTimeStampBetween(Instant dateFrom, Instant dateTo);
}

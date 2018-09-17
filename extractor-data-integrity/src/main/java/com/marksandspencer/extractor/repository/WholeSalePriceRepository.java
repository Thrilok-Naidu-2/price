package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.price.WholeSalePrice;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface WholeSalePriceRepository  extends MongoRepository<WholeSalePrice, String> , PriceRepositoryDistinct {
}

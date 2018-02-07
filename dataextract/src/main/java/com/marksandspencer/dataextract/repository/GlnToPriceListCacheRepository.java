package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.cache.GlnToPriceListCache;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GlnToPriceListCacheRepository extends MongoRepository<GlnToPriceListCache, String> {
	List<GlnToPriceListCache> findAll();
}
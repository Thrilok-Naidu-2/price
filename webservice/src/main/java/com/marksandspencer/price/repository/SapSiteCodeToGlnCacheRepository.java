package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.cache.SapSiteCodeToGlnCache;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SapSiteCodeToGlnCacheRepository  extends MongoRepository<SapSiteCodeToGlnCache, String> {

	List<SapSiteCodeToGlnCache> findAll();
}
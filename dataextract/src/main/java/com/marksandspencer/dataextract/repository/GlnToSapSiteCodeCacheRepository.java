package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.cache.GlnToSapSiteCodeCache;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GlnToSapSiteCodeCacheRepository extends MongoRepository<GlnToSapSiteCodeCache, String> {
	List<GlnToSapSiteCodeCache> findAll();
}

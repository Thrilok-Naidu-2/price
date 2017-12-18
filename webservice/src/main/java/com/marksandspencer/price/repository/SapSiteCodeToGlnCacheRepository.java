package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.cache.SapSiteCodeToGlnCache;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SapSiteCodeToGlnCacheRepository {

	List<SapSiteCodeToGlnCache> findAll();
}
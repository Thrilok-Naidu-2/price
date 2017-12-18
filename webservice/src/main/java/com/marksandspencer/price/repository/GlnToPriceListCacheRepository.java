package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.cache.GlnToPriceListCache;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GlnToPriceListCacheRepository {

	List<GlnToPriceListCache> findAll();

}
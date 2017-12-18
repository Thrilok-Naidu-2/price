package com.marksandspencer.price.cache;


import com.marksandspencer.price.domain.cache.GlnToPriceListCache;
import com.marksandspencer.price.domain.cache.SapSiteCodeToGlnCache;
import com.marksandspencer.price.repository.GlnToPriceListCacheRepository;
import com.marksandspencer.price.repository.SapSiteCodeToGlnCacheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class CacheLoader implements ApplicationListener<ApplicationReadyEvent> {

	private final SapSiteCodeToGlnCacheRepository sapSiteCodeToGlnCacheRepository;

	private final GlnToPriceListCacheRepository glnToPriceListCacheRepository;

	private volatile List<SapSiteCodeToGlnCache> sapSiteCodeToGlnCacheList;

	private volatile List<GlnToPriceListCache> glnToPriceListCacheList;

	@Autowired
	public CacheLoader(SapSiteCodeToGlnCacheRepository sapSiteCodeToGlnCacheRepository, GlnToPriceListCacheRepository glnToPriceListCacheRepository) {
		this.sapSiteCodeToGlnCacheRepository = sapSiteCodeToGlnCacheRepository;
		this.glnToPriceListCacheRepository = glnToPriceListCacheRepository;
	}

	public void refreshSapSiteCodeToGlnCache() {
		sapSiteCodeToGlnCacheList = Collections.unmodifiableList(sapSiteCodeToGlnCacheRepository.findAll());
	}

	public void refreshGlnToPriceListCache() {
		glnToPriceListCacheList = Collections.unmodifiableList(glnToPriceListCacheRepository.findAll());
	}

	public List<SapSiteCodeToGlnCache> getSapSiteCodeToGlnCacheList() {
		if (sapSiteCodeToGlnCacheList == null) {
			refreshSapSiteCodeToGlnCache();
		}

		return sapSiteCodeToGlnCacheList;
	}

	public List<GlnToPriceListCache> getGlnToPriceListCacheList() {
		if (glnToPriceListCacheList == null) {
			refreshGlnToPriceListCache();
		}

		return glnToPriceListCacheList;
	}

	@Scheduled(cron = "00 00 01 * * *")
	public void scheduledRefresh() {
		refreshSapSiteCodeToGlnCache();
		refreshGlnToPriceListCache();
	}

	@Override
	public void onApplicationEvent(final ApplicationReadyEvent event) {
		refreshSapSiteCodeToGlnCache();
		refreshGlnToPriceListCache();
	}
}
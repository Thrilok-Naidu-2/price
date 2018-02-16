package com.marksandspencer.dataextract.cache;

import com.marksandspencer.dataextract.domain.cache.GlnToPriceListCache;
import com.marksandspencer.dataextract.domain.cache.GlnToSapSiteCodeCache;
import com.marksandspencer.dataextract.repository.GlnToPriceListCacheRepository;
import com.marksandspencer.dataextract.repository.GlnToSapSiteCodeCacheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class CacheLoader implements ApplicationListener<ApplicationReadyEvent> {

	private final GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

	private final GlnToPriceListCacheRepository glnToPriceListCacheRepository;

	private volatile List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheList;

	private volatile List<GlnToPriceListCache> glnToPriceListCacheList;

	@Autowired
	public CacheLoader(GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository, GlnToPriceListCacheRepository glnToPriceListCacheRepository) {
		this.glnToSapSiteCodeCacheRepository = glnToSapSiteCodeCacheRepository;
		this.glnToPriceListCacheRepository = glnToPriceListCacheRepository;
	}

	public void refreshSapSiteCodeToGlnCache() {
		glnToSapSiteCodeCacheList = Collections.unmodifiableList(glnToSapSiteCodeCacheRepository.findAll());
	}

	public void refreshGlnToPriceListCache() {
		glnToPriceListCacheList = Collections.unmodifiableList(glnToPriceListCacheRepository.findAll());
	}

	public List<GlnToSapSiteCodeCache> getGlnToSapSiteCodeCacheList() {
		if (glnToSapSiteCodeCacheList == null) {
			refreshSapSiteCodeToGlnCache();
		}
		return glnToSapSiteCodeCacheList;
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

	public void refresh() {
		refreshSapSiteCodeToGlnCache();
		refreshGlnToPriceListCache();
	}

	@Override
	public void onApplicationEvent(final ApplicationReadyEvent event) {
		refreshSapSiteCodeToGlnCache();
		refreshGlnToPriceListCache();
	}
}

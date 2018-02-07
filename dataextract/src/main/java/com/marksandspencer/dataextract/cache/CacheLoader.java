package com.marksandspencer.dataextract.cache;

import com.marksandspencer.dataextract.domain.cache.GlnToPriceListCache;
import com.marksandspencer.dataextract.repository.GlnToPriceListCacheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class CacheLoader implements ApplicationListener<ApplicationReadyEvent> {

	private final GlnToPriceListCacheRepository glnToPriceListCacheRepository;

	private volatile List<GlnToPriceListCache> glnToPriceListCacheList;

	@Autowired
	public CacheLoader(GlnToPriceListCacheRepository glnToPriceListCacheRepository) {
		this.glnToPriceListCacheRepository = glnToPriceListCacheRepository;
	}

	public void refreshGlnToPriceListCache() {
		glnToPriceListCacheList = Collections.unmodifiableList(glnToPriceListCacheRepository.findAll());
	}

	public List<GlnToPriceListCache> getGlnToPriceListCacheList() {
		if (glnToPriceListCacheList == null) {
			refreshGlnToPriceListCache();
		}
		return glnToPriceListCacheList;
	}

	@Scheduled(cron = "00 00 01 * * *")
	public void scheduledRefresh() {
		refreshGlnToPriceListCache();
	}

	@Override
	public void onApplicationEvent(final ApplicationReadyEvent event) {
		refreshGlnToPriceListCache();
	}

	public void refresh() {
		refreshGlnToPriceListCache();
	}
}

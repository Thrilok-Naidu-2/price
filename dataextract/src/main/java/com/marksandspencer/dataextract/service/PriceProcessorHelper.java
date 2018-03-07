package com.marksandspencer.dataextract.service;

import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceProcessorHelper {

	private final CacheLoader cacheLoader;

	@Autowired
	public PriceProcessorHelper(final CacheLoader cacheLoader) {
		this.cacheLoader = cacheLoader;
	}

	public Date getYesterday() throws ParseException {
		Calendar c = Calendar.getInstance();
		c.add(Calendar.DATE, -1);
		SimpleDateFormat sdf = new SimpleDateFormat(("yyyy-MM-dd"));
		Date yesterdayWithoutTime = sdf.parse(sdf.format(c.getTime()));
		return yesterdayWithoutTime;
	}

	public List<String> getStoresForPriceList(final String priceList) {
		List<String> glnForPriceList = getGlnForPriceList(priceList);
		List<String> stores = getStoresForGlns(glnForPriceList);
		return stores;
	}

	private List<String> getGlnForPriceList(final String priceList) {
		List<GlnToPriceListCache> cacheLoaderGlnToPriceListCacheList = cacheLoader.getGlnToPriceListCacheList();
		List<String> filteredGlns = cacheLoaderGlnToPriceListCacheList.stream().filter(glnToPrice -> isGlnCorrespondingToPriceList(glnToPrice, priceList)).map(glnToPriceFiltered -> glnToPriceFiltered.getId()).collect(Collectors.toList());
		return filteredGlns;
	}

	private List<String> getStoresForGlns(final List<String> glns) {
		List<GlnToSapSiteCodeCache> cacheLoaderGlnToSapSiteCodeCacheList = cacheLoader.getGlnToSapSiteCodeCacheList();
		List<String> filteredStoreIds = cacheLoaderGlnToSapSiteCodeCacheList.stream().filter(glnToSapSiteCode -> isSapSiteCodeCorrespondingToGln(glnToSapSiteCode, glns)).map(glnToSapSiteCodeFiltered -> glnToSapSiteCodeFiltered.getValue()).collect(Collectors.toList());
		return filteredStoreIds;
	}

	private boolean isGlnCorrespondingToPriceList(final GlnToPriceListCache glnToPriceList, final String priceList) {
		return glnToPriceList != null && glnToPriceList.getValue() != null && glnToPriceList.getValue().equals(priceList);
	}

	private boolean isSapSiteCodeCorrespondingToGln(final GlnToSapSiteCodeCache glnToSapSiteCode, final List<String> glns) {
		return glnToSapSiteCode != null && glnToSapSiteCode.getId() != null && glns.stream().anyMatch(glnToSapSiteCode.getId()::equalsIgnoreCase);
	}

}

package com.marksandspencer.price.factory;

import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.domain.PriceListToOrganisationCache;

import java.util.ArrayList;
import java.util.List;

public class CacheLoaderFactory {

	public static List<GlnToPriceListCache> getGlnToPricelist() {
		GlnToPriceListCache glnToPriceListCache = new GlnToPriceListCache();
		glnToPriceListCache.setId("001001001");
		glnToPriceListCache.setValue("1000");

		GlnToPriceListCache glnToPriceListCache1 = new GlnToPriceListCache();
		glnToPriceListCache1.setId("002001002");
		glnToPriceListCache1.setValue("05");

		List<GlnToPriceListCache> glnToPriceListCacheList = new ArrayList<>();
		glnToPriceListCacheList.add(glnToPriceListCache);
		glnToPriceListCacheList.add(glnToPriceListCache1);

		return glnToPriceListCacheList;
	}

	public static List<PriceListToOrganisationCache> getPricelistToOrganisation() {
		PriceListToOrganisationCache priceListToOrganisationCache = new PriceListToOrganisationCache();
		priceListToOrganisationCache.setId("30");
		priceListToOrganisationCache.setValue("1000");

		PriceListToOrganisationCache priceListToOrganisationCache1 = new PriceListToOrganisationCache();
		priceListToOrganisationCache1.setId("31");
		priceListToOrganisationCache1.setValue("6000");

		List<PriceListToOrganisationCache> priceListToOrganisationCacheList = new ArrayList<>();
		priceListToOrganisationCacheList.add(priceListToOrganisationCache);
		priceListToOrganisationCacheList.add(priceListToOrganisationCache1);

		return priceListToOrganisationCacheList;
	}

	public static List<GlnToSapSiteCodeCache> getGlnToSapSiteCode() {
		GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
		glnToSapSiteCodeCache.setId("001001001");
		glnToSapSiteCodeCache.setValue("000123");

		GlnToSapSiteCodeCache glnToSapSiteCodeCache1 = new GlnToSapSiteCodeCache();
		glnToSapSiteCodeCache1.setId("002001002");
		glnToSapSiteCodeCache1.setValue("000456");

		List<GlnToSapSiteCodeCache> glnToSapSiteCodeCacheList = new ArrayList<>();
		glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache);
		glnToSapSiteCodeCacheList.add(glnToSapSiteCodeCache1);

		return glnToSapSiteCodeCacheList;
	}
}

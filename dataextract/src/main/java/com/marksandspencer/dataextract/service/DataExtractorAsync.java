package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;

import com.mongodb.Mongo;
import com.mongodb.MongoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.configuration.Constant.RETAIL;

public class DataExtractorAsync<T> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final RetailPriceRepository retailPriceRepository;

    private final WholesalePriceRepository wholesalePriceRepository;

    private final BlobManager blobManager;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

    private final String SETTING_EXTRACT_STATUS_TO = "setting extract status to ";

	private final CacheLoader cacheLoader;

    public DataExtractorAsync(
            final RetailPriceRepository retailPriceRepository,
            final WholesalePriceRepository wholesalePriceRepository,
            final BlobManager blobManager,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper,
	        final CacheLoader cacheLoader) {
        this.retailPriceRepository = retailPriceRepository;
        this.wholesalePriceRepository = wholesalePriceRepository;
        this.blobManager = blobManager;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
		this.cacheLoader = cacheLoader;
    }

    @Async
    public Future<String> startDataExtractForSalesOrgAndPriceListAsync(String salesOrg, String priceList, String priceType) {
        //Please note that the STARTED status need to be set by the client before calling this method.
        //The reason is to be able to return the right status and timing information in the response to the client
        //that would not be easily achievable if the status is set in this method.
        try {
            logger.debug("Getting all documents for extract");

			List<String> glnForPriceList = getGlnForPriceList(priceList);
			List<String> stores = getStoresForGlns(glnForPriceList);

			List<? extends Price> prices;
			if (priceType.equals(RETAIL)) {
			    prices = filterPrices(retailPriceRepository.findRetailPriceBySalesOrgAndPriceListForDate(salesOrg, priceList, getYesterday(), stores), salesOrg, priceList, stores);
            } else {
			    prices = filterPrices(wholesalePriceRepository.findWholesalePriceBySalesOrgAndPriceListForDate(salesOrg, priceList, getYesterday(), stores), salesOrg, priceList, stores);
            }

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(prices);

            logger.debug("Uploading JSON file to blob store");
            blobManager.uploadFile(jsonExtract);

            logger.debug(SETTING_EXTRACT_STATUS_TO + COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (Throwable throwable) {
            logger.error("Extraction failed for `" + statusHelper.getExtractName() + "`", throwable);

            logger.debug(SETTING_EXTRACT_STATUS_TO + FAILED);
            setExtractionStatusIgnoreError(FAILED);
            throw new NoExtractCreatedException(throwable.getMessage());
        }
        return new AsyncResult<>("");
    }

    protected List<? extends Price> filterPrices(List<? extends Price> prices, String salesOrg, String priceList, List<String> stores) {
        // remove unwanted price hierarchies
        prices = prices.stream().map(price -> filterPriceForRequiredNodeIds(price, salesOrg, priceList, stores)).collect(Collectors.toList());

        // remove historic prices
        prices =  prices.stream().map(price -> filterPriceListForCurrentPrices(price)).collect(Collectors.toList());

        return prices;
    }

    private Price filterPriceForRequiredNodeIds(final Price price, String salesOrg, String priceList, List<String> stores) {
        List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().filter(ph -> containsCorrectNodeId(ph, salesOrg, priceList, stores)).collect(Collectors.toList());
        price.setPriceHierarchies(newPriceHierarchyList);
        return price;
    }

    private boolean containsCorrectNodeId(PriceHierarchy ph, String salesOrg, String priceList, List<String> stores) {
        return (ph.getNodeId().equalsIgnoreCase(salesOrg) || ph.getNodeId().equalsIgnoreCase(priceList) || stores.stream().anyMatch(ph.getNodeId()::equalsIgnoreCase));
    }

    private Date getYesterday() throws ParseException {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, -1);
        SimpleDateFormat sdf = new SimpleDateFormat(("yyyy-MM-dd"));
        Date yesterdayWithoutTime = sdf.parse(sdf.format(c.getTime()));
        return yesterdayWithoutTime;
    }

    private Price filterPriceListForCurrentPrices(final Price price) {
        price.getPriceHierarchies().forEach(priceHierarchy -> priceHierarchy.setPriceInfoList(priceHierarchy.getPriceInfoList().stream().filter(priceInfo -> isCurrentPrice(priceInfo)).collect(Collectors.toList())));
		List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().filter(priceHierarchy -> !priceHierarchy.getPriceInfoList().isEmpty()).collect(Collectors.toList());
		price.setPriceHierarchies(newPriceHierarchyList);
		return price;
    }

    private boolean isCurrentPrice(final PriceInfo priceInfo) {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate validTo = priceInfo.getValidTo();
        if (validTo.isAfter(yesterday)) {
            return true;
        } else return false;
    }

    /**
     * Attempts to save the status but ignores any kind of exception in case of failure.
     * Should be used only when trying to save the state for a previous error
     * and therefore enough to report the original error.
     */
    private void setExtractionStatusIgnoreError(final ExtractStatus status) {
        try {
            logger.debug(SETTING_EXTRACT_STATUS_TO + status);
            statusHelper.setExtractionStatus(status);
        } catch (Throwable throwable) {
            logger.warn("Failed to set extract status to `" + status + "` for extract `" + statusHelper.getExtractName() + "`");
        }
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

    public Mongo mongo() throws Exception {
        return new MongoClient("localhost", 27017);
    }

    public MongoTemplate mongoTemplate() throws Exception {
        return new MongoTemplate(mongo(), "regDB");
    }
}

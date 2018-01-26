package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.PriceRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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


public class DataExtractorAsync<T> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PriceRepository repository;

    private final BlobManager blobManager;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

    private final String settingExtractStatusText = "setting extract status to ";

    public DataExtractorAsync(
            //final MongoRepository<T, ? extends Serializable> repository,
            final PriceRepository repository,
            final BlobManager blobManager,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        this.repository = repository;
        this.blobManager = blobManager;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
    }

    @Async
    public Future<String> startFullDataExtractAsync() {
        //Please note that the STARTED status need to be set by the client before calling this method.
        //The reason is to be able to return the right status and timing information in the response to the client
        //that would not be easily achievable if the status is set in this method.
        try {
            logger.debug("Getting all documents for extract");
            final List<Price> entities = repository.findAll();

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(entities);

            logger.debug("Uploading JSON file to blob store");
            blobManager.uploadFile(jsonExtract);

            logger.debug(settingExtractStatusText + COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (Throwable throwable) {
            logger.error("Extraction failed for `" + statusHelper.getExtractName() + "`", throwable);

            logger.debug(settingExtractStatusText + FAILED);
            setExtractionStatusIgnoreError(FAILED);

            throw new NoExtractCreatedException(throwable.getMessage());
        }
        return new AsyncResult<>("");
    }

    @Async
    public Future<String> startDataExtractForSalesOrgAndPriceListAsync(String salesOrg, String priceList) {
        //Please note that the STARTED status need to be set by the client before calling this method.
        //The reason is to be able to return the right status and timing information in the response to the client
        //that would not be easily achievable if the status is set in this method.
        try {
            logger.debug("Getting all documents for extract");

            List<Price> prices = filterPrices(repository.findBySalesOrgAndPriceListForDate(salesOrg, priceList, getYesterday()), salesOrg, priceList);

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(prices);

            logger.debug("Uploading JSON file to blob store");
            blobManager.uploadFile(jsonExtract);

            logger.debug(settingExtractStatusText + COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (Throwable throwable) {
            logger.error("Extraction failed for `" + statusHelper.getExtractName() + "`", throwable);

            logger.debug(settingExtractStatusText + FAILED);
            setExtractionStatusIgnoreError(FAILED);
            throw new NoExtractCreatedException(throwable.getMessage());
        }
        return new AsyncResult<>("");
    }

    protected List<Price> filterPrices(List<Price> prices, String salesOrg, String priceList) {
        // remove unwanted price hierarchies
        prices = prices.stream().map(price -> filterPriceForRequiredPriceList(price, salesOrg, priceList)).collect(Collectors.toList());

        // remove historic prices
        prices =  prices.stream().map(price -> filterPriceListForCurrentPrices(price)).collect(Collectors.toList());

        return prices;
    }



    private Price filterPriceForRequiredPriceList(final Price price, String salesOrg, String priceList) {
        List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().filter(ph -> containsCorrectNodeId(ph, salesOrg, priceList)).collect(Collectors.toList());
        price.setPriceHierarchies(newPriceHierarchyList);
        return price;
    }

    private boolean containsCorrectNodeId(PriceHierarchy ph, String salesOrg, String priceList) {
        return (ph.getNodeId().equalsIgnoreCase(salesOrg) || ph.getNodeId().equalsIgnoreCase(priceList));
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
            logger.debug(settingExtractStatusText + status);
            statusHelper.setExtractionStatus(status);
        } catch (Throwable throwable) {
            logger.warn("Failed to set extract status to `" + status + "` for extract `" + statusHelper.getExtractName() + "`");
        }
    }

}

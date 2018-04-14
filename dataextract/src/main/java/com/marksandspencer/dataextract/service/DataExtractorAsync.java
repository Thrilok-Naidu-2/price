package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.PriceDataExtractRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;

public class DataExtractorAsync<T> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String SETTING_EXTRACT_STATUS_TO = "setting extract status to ";

	private final PriceDataExtractRepository priceRepository;

    private final BlobManager blobManagerJson;

    private final BlobManager blobManagerZipped;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

	private final PriceProcessorHelper priceProcessorHelper;

	private final PriceFilterPostProcessor priceFilterPostProcessor;

    public DataExtractorAsync(
            final PriceDataExtractRepository priceRepository,
            final BlobManager blobManagerJson,
            final BlobManager blobManagerZipped,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper,
			final PriceProcessorHelper priceProcessorHelper,
			final PriceFilterPostProcessor priceFilterPostProcessor) {
        this.priceRepository = priceRepository;
        this.blobManagerJson = blobManagerJson;
        this.blobManagerZipped = blobManagerZipped;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
		this.priceProcessorHelper = priceProcessorHelper;
		this.priceFilterPostProcessor = priceFilterPostProcessor;
    }

    @Async
    public Future<String> startDataExtractForSalesOrgAndPriceListAsync(String salesOrg, String priceList) {
        //Please note that the STARTED status need to be set by the client before calling this method.
        //The reason is to be able to return the right status and timing information in the response to the client
        //that would not be easily achievable if the status is set in this method.
        try {
            logger.debug("Getting all documents for extract");

			List<String> stores = priceProcessorHelper.getStoresForPriceList(priceList);
			Date yesterday = priceProcessorHelper.getYesterday();

			List<? extends Price> prices = priceRepository.findPriceBySalesOrgAndPriceListForDate(salesOrg, priceList, yesterday, stores);

			List<? extends Price> filteredPrices = priceFilterPostProcessor.filterPrices(prices, salesOrg, priceList, stores);

			List<? extends com.marksandspencer.dataextract.domain.mapper.objects.Price> mappedPrices = getMappedPrices(filteredPrices);

            logger.debug("Creating JSON file for extract");
            final String jsonExtract = extractUtility.createJsonFile(mappedPrices);

            logger.debug("Uploading JSON file to blob store");
            blobManagerJson.uploadFile(jsonExtract);

            // zip file
	        String zippedExtractFile = extractUtility.compress(jsonExtract);
	        // this is the zip file ... need to make zip the same extract
	        logger.debug("Uploading zipped extract: " + zippedExtractFile);
	        blobManagerZipped.uploadFile(zippedExtractFile);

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

	private List<com.marksandspencer.dataextract.domain.mapper.objects.Price> getMappedPrices(final List<? extends Price> filteredPrices) {
		List<com.marksandspencer.dataextract.domain.mapper.objects.Price> mappedPrices =  new ArrayList<>();
		filteredPrices.forEach( (price) -> mappedPrices.add(PriceMapper.mapPrice(price)) );
		return mappedPrices;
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
}

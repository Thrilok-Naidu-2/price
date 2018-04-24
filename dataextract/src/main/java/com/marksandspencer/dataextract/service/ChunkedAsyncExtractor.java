package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.ChunkedProcessingConfig;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.joda.time.LocalDate;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static java.util.concurrent.Executors.newFixedThreadPool;
import static java.util.concurrent.TimeUnit.SECONDS;

public class ChunkedAsyncExtractor<T> implements AsyncExtractor {

	private final Log logger = LogFactory.getLog(getClass());

	private final BlobManager blobManagerJson;

	private final BlobManager blobManagerZipped;

	private final FailSafeDataExtractStatusHelper statusHelper;

	private final DataExtractUtils dataExtractUtils;

	private final Chunker<T> chunker;

	private final FailSafeChunkExtractor chunkExtractor;

	private final ChunkedProcessingConfig chunkedProcessingConfig;

	private final PriceProcessorHelper priceProcessorHelper;

	public ChunkedAsyncExtractor(
			BlobManager blobManagerJson,
			BlobManager blobManagerZipped,
			FailSafeDataExtractStatusHelper statusHelper,
			DataExtractUtils dataExtractUtils,
			Chunker<T> chunker,
			FailSafeChunkExtractor chunkExtractor,
			ChunkedProcessingConfig chunkedProcessingConfig,
			PriceProcessorHelper priceProcessorHelper) {
		this.blobManagerJson = blobManagerJson;
		this.blobManagerZipped = blobManagerZipped;
		this.statusHelper = statusHelper;
		this.dataExtractUtils = dataExtractUtils;
		this.chunker = chunker;
		this.chunkExtractor = chunkExtractor;
		this.chunkedProcessingConfig = chunkedProcessingConfig;
		this.priceProcessorHelper = priceProcessorHelper;
	}

	@Async
	@Override
	public Future<String> startDataExtractForSalesOrgAndPriceListAsync(String salesOrg, String priceList) {
		//Please note that the STARTED status need to be set by the client before calling this method.
		//The reason is to be able to return the right status and timing information in the response to the client
		//that would not be easily achievable if the status is set in this method.
		try {

			List<String> stores = priceProcessorHelper.getStoresForPriceList(priceList);

			Date yesterday = LocalDate.now().minusDays(1).toDate();

			final List<Pageable> chunkRequests = chunker.getChunkRequests(salesOrg, priceList, yesterday, stores);

			final ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>(chunkRequests.size());

			ExecutorService executor = newFixedThreadPool(chunkedProcessingConfig.getQueryThreadNo());

			chunkRequests.forEach(chunkRequest -> executor.execute(() -> chunkExtractor.extractChunkRetryIfFails(chunkRequest, chunksWithExtractFiles,
					salesOrg, priceList, yesterday, stores)));

			executor.shutdown();

			executor.awaitTermination(chunkedProcessingConfig.getEstimatedTimeToCreateInSec() * 2, SECONDS);

			chunker.verifyAllChunksSucceeded(chunkRequests, chunksWithExtractFiles);

			List<String> chunkExtractFilesInOrder = chunker.getChunkExtractFilesInOrder(chunksWithExtractFiles);

			String mergedExtractFile = dataExtractUtils.mergeJsonArrayChunkFiles(chunkExtractFilesInOrder);

			logger.debug("Uploading merged extract: " + mergedExtractFile);
			blobManagerJson.uploadFile(mergedExtractFile);

			// zip file
			String zippedExtractFile = dataExtractUtils.compress(mergedExtractFile);
			// this is the zip file ... need to make zip the same extract
			logger.debug("Uploading zipped extract: " + zippedExtractFile);
			blobManagerZipped.uploadFile(zippedExtractFile);

			statusHelper.setExtractStatusRetryIfFails(COMPLETED);

			deleteTempFiles(chunkExtractFilesInOrder, mergedExtractFile, zippedExtractFile);

		} catch (Throwable throwable) {
			logger.error("Data extract failed", throwable);

			statusHelper.setExtractionStatusIgnoreError(FAILED);
			throw new NoExtractCreatedException(throwable.getMessage());
		}
		return new AsyncResult<>("");
	}

	private void deleteTempFiles(Collection<String> chunkExtractFiles, String mergedExtractFile, String zippedExtractFile) {
		if (chunkedProcessingConfig.isDeleteTempFiles()) {
			Set<String> filesToDelete = new HashSet<>(chunkExtractFiles);
			filesToDelete.add(mergedExtractFile);
			filesToDelete.add(zippedExtractFile);
			dataExtractUtils.deleteFilesIgnoreError(filesToDelete);
		}
	}
}

package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.ChunkedAsyncExtractor;
import com.marksandspencer.dataextract.service.Chunker;
import com.marksandspencer.dataextract.service.FailSafeChunkExtractor;
import com.marksandspencer.dataextract.service.FailSafeDataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.marksandspencer.utils.middleware")
public class WholesalePriceExtractConfig {

	private static final String WHOLESALE_PRICE_TEMP_JSON_FILE_NAME = "wholesaleprice.json";

	//This is a global name that needs to be unique across all services.
	public static final String WHOLESALE_PRICE_EXTRACT_STATUS_RECORD_NAME = "Wholesale";

	@Bean
	public BlobContext wholesalePriceBlobContext(@Value("${storage.blob.resourceContext.wholesalePriceExtract.blobName}") final String blobName,
												 @Value("${storage.blob.resourceContext.wholesalePriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
												 @Value("${storage.blob.resourceContext.wholesalePriceExtract.containerName}") final String containerName,
												 @Value("${storage.blob.resourceContext.wholesalePriceExtract.extractInterval}") final int extractInterval) {
		return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
	}

	private int getAccessPolicyDuration(int extractInterval) {
		//We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
		return extractInterval + 1;
	}

	@Bean
	public BlobManager wholesalePriceBlobManager(CloudBlobService cloudBlobService, BlobContext wholesalePriceBlobContext) {
		return new BlobManager(cloudBlobService, wholesalePriceBlobContext);
	}

	@Bean
	public ExtractUtility wholesalePriceExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
		return new ExtractUtility(tempDir, WHOLESALE_PRICE_TEMP_JSON_FILE_NAME);
	}

	@Bean
	public ExtractTimeUtils wholesalePriceExtractTimeUtils(
			@Value("${storage.blob.resourceContext.wholesalePriceExtract.extractInterval}") int extractInterval,
			@Value("${storage.blob.resourceContext.wholesalePriceExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
		return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec);
	}

	@Bean
	public DataExtractStatusHelper wholesalePriceDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			ExtractTimeUtils wholesalePriceExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, wholesalePriceExtractTimeUtils, WHOLESALE_PRICE_EXTRACT_STATUS_RECORD_NAME);
	}

	@Bean
	public ChunkedAsyncExtractor<Price> wholesalePriceExtractChunkedAsyncExtractor(
			BlobManager wholesalePriceBlobManager,
			FailSafeDataExtractStatusHelper wholesalePriceExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils wholesalePriceExtractDataExtractUtils,
			Chunker<Price> wholesalePriceExtractChunker,
			FailSafeChunkExtractor<Price> wholesalePriceExtractFailSafeChunkExtractor,
			WholesalePriceExtractProcessingConfig processingConfig){
		return new ChunkedAsyncExtractor<>(wholesalePriceBlobManager, wholesalePriceExtractFailSafeDataExtractStatusHelper, wholesalePriceExtractDataExtractUtils, wholesalePriceExtractChunker, wholesalePriceExtractFailSafeChunkExtractor, processingConfig);
	}
/**
	@Bean
	public ChunkedAsyncExtractor<Product> candhExtractChunkedAsyncExtractor(
			BlobManager candhExtractBlobManager,
			FailSafeDataExtractStatusHelper candhExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils candhExtractDataExtractUtils,
			Chunker<Product> candhExtractChunker,
			FailSafeChunkExtractor<Product> candhExtractFailSafeChunkExtractor,
			WholesalePriceExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(candhExtractBlobManager, candhExtractFailSafeDataExtractStatusHelper, candhExtractDataExtractUtils, candhExtractChunker, candhExtractFailSafeChunkExtractor, processingConfig);
	} **/

	@Bean
	public DataExtractService wholesalePriceDataExtractService(
			DataExtractStatusHelper wholesalePriceDataExtractStatusHelper,
			DataExtractorAsync wholesalePriceDataExtractorAsync) {
		return new DataExtractServiceImpl(wholesalePriceDataExtractStatusHelper, wholesalePriceDataExtractorAsync);
	}

	@Bean
	public ResponseBuilder wholesalePriceResponseBuilder(ExtractTimeUtils wholesalePriceExtractTimeUtils, BlobManager wholesalePriceBlobManager) {
		return new ResponseBuilder(wholesalePriceExtractTimeUtils, wholesalePriceBlobManager);
	}

}

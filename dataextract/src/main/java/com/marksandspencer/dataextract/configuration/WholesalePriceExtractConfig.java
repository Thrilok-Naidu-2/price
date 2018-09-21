package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.WholesalePriceExtractQueries;
import com.marksandspencer.dataextract.service.ChunkExtractor;
import com.marksandspencer.dataextract.service.Chunker;
import com.marksandspencer.dataextract.service.FailSafeChunkExtractor;
import com.marksandspencer.dataextract.service.ChunkedAsyncExtractor;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.FailSafeDataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.dataextract.service.PriceFilterPostProcessor;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WholesalePriceExtractConfig {

	private static final String TEMP_FILE_PREFIX = "wholesale_price_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "wholesaleprice";

	@Bean("wholesalePriceBlobContextJson")
	public DataExtractBlobContext wholesalePriceBlobContextJson(@Value("${storage.blob.resourceContext.wholesalePriceExtract.blobName}") final String blobName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.containerName}") final String containerName,
	                                                            WholesalePriceExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("wholesalePriceBlobContextZipped")
	public DataExtractBlobContext wholesalePriceBlobContextZipped(@Value("${storage.blob.resourceContext.wholesalePriceExtract.blobNameZipped}") final String blobName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.containerName}") final String containerName,
	                                                              WholesalePriceExtractProcessingConfig	processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("wholesalePriceBlobManagerJson")
	public BlobManager wholesalePriceBlobManagerJson(CloudBlobService cloudBlobService,
	                                                 @Qualifier(value = "wholesalePriceBlobContextJson") BlobContext wholesalePriceBlobContextJson) {
		return new BlobManager(cloudBlobService, wholesalePriceBlobContextJson);
	}

	@Bean("wholesalePriceBlobManagerZipped")
	public BlobManager wholesalePriceBlobManagerZipped(CloudBlobService cloudBlobService,
	                                                 @Qualifier(value = "wholesalePriceBlobContextZipped") BlobContext wholesalePriceBlobContextZipped) {
		return new BlobManager(cloudBlobService, wholesalePriceBlobContextZipped);
	}

	@Bean
	public DataExtractTimeUtils wholesalePriceExtractDataExtractTimeUtils(WholesalePriceExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils wholesalePriceExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder wholesalePriceResponseBuilder(DataExtractTimeUtils wholesalePriceExtractDataExtractTimeUtils,
														 ParallelDataExtractUtils parallelDataExtractUtils,
														 @Qualifier(value = "wholesalePriceBlobManagerJson") BlobManager wholesalePriceBlobManagerJson,
														 @Qualifier(value = "wholesalePriceBlobManagerZipped") BlobManager wholesalePriceBlobManagerZipped) {
		return new ResponseBuilder(wholesalePriceExtractDataExtractTimeUtils, parallelDataExtractUtils, wholesalePriceBlobManagerJson, wholesalePriceBlobManagerZipped);
	}

	@Bean
	public DataExtractStatusHelper wholesalePriceExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils wholesalePriceExtractDataExtractTimeUtils,
			ParallelExtractProcessingConfig parallelExtractProcessingConfig) {
		return new DataExtractStatusHelper(dataExtractStatusRepository, wholesalePriceExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME, parallelExtractProcessingConfig);
	}

	@Bean
	public FailSafeProcessor wholesalePriceExtractFailSafeProcessor(WholesalePriceExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper wholesalePriceExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper wholesalePriceExtractDataExtractStatusHelper,
			FailSafeProcessor wholesalePriceExtractFailSafeProcessor) {
		return new FailSafeDataExtractStatusHelper(wholesalePriceExtractDataExtractStatusHelper, wholesalePriceExtractFailSafeProcessor);
	}

	@Bean
	public Chunker<WholesalePrice> wholesalePriceExtractChunker(WholesalePriceExtractQueries dataExtractQueries, WholesalePriceExtractProcessingConfig processingConfig) {
		return new Chunker<>(dataExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<WholesalePrice> wholesalePriceExtractChunkExtractor(WholesalePriceExtractQueries dataExtractQueries, DataExtractUtils wholesalePriceExtractDataExtractUtils, PriceFilterPostProcessor priceFilterPostProcessor) {
		return new ChunkExtractor<>(dataExtractQueries, wholesalePriceExtractDataExtractUtils, priceFilterPostProcessor);
	}

	@Bean
	public FailSafeChunkExtractor<WholesalePrice> wholesalePriceExtractFailSafeChunkExtractor(ChunkExtractor<WholesalePrice> wholesalePriceExtractChunkExtractor, FailSafeProcessor wholesalePriceExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(wholesalePriceExtractChunkExtractor, wholesalePriceExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<WholesalePrice> wholesalePriceExtractChunkedAsyncExtractor(
			@Qualifier(value = "wholesalePriceBlobManagerJson") BlobManager wholesalePriceBlobManagerJson,
			@Qualifier(value = "wholesalePriceBlobManagerZipped") BlobManager wholesalePriceBlobManagerZipped,
			FailSafeDataExtractStatusHelper wholesalePriceExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils wholesalePriceExtractDataExtractUtils,
			Chunker<WholesalePrice> wholesalePriceExtractChunker,
			FailSafeChunkExtractor<WholesalePrice> wholesalePriceExtractFailSafeChunkExtractor,
			WholesalePriceExtractProcessingConfig processingConfig,
			PriceProcessorHelper priceProcessorHelper) {
		return new ChunkedAsyncExtractor<>(wholesalePriceBlobManagerJson, wholesalePriceBlobManagerZipped, wholesalePriceExtractFailSafeDataExtractStatusHelper, wholesalePriceExtractDataExtractUtils,
				wholesalePriceExtractChunker, wholesalePriceExtractFailSafeChunkExtractor, processingConfig, priceProcessorHelper);
	}

	@Bean
	public DataExtractService wholesalePriceExtractDataExtractService(
			DataExtractStatusHelper wholesalePriceExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<WholesalePrice> wholesalePriceExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(wholesalePriceExtractDataExtractStatusHelper, wholesalePriceExtractChunkedAsyncExtractor);
	}
}

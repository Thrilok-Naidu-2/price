package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.FailSafeDataExtractStatusHelper;

import org.springframework.beans.factory.annotation.Qualifier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RetailPriceExtractConfig {

	private static final String TEMP_FILE_PREFIX = "retail_price_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "retailprice";

	@Bean("retailPriceBlobContextJson")
	public DataExtractBlobContext retailPriceBlobContextJson(@Value("${storage.blob.resourceContext.retailPriceExtract.blobName}") final String blobName,
	                                              @Value("${storage.blob.resourceContext.retailPriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
	                                              @Value("${storage.blob.resourceContext.retailPriceExtract.containerName}") final String containerName,
	                                              RetailPriceExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("retailPriceBlobContextZipped")
	public DataExtractBlobContext retailPriceBlobContextZipped(@Value("${storage.blob.resourceContext.retailPriceExtract.blobNameZipped}") final String blobName,
	                                              @Value("${storage.blob.resourceContext.retailPriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
	                                              @Value("${storage.blob.resourceContext.retailPriceExtract.containerName}") final String containerName,
	                                                RetailPriceExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("retailPriceBlobManagerJson")
	public BlobManager retailPriceBlobManagerJson(CloudBlobService cloudBlobService, @Qualifier(value = "retailPriceBlobContextJson") BlobContext retailPriceBlobContextJson) {
		return new BlobManager(cloudBlobService, retailPriceBlobContextJson);
	}

	@Bean("retailPriceBlobManagerZipped")
	public BlobManager retailPriceBlobManagerZipped(CloudBlobService cloudBlobService, @Qualifier(value = "retailPriceBlobContextZipped") BlobContext retailPriceBlobContextZipped) {
		return new BlobManager(cloudBlobService, retailPriceBlobContextZipped);
	}

	@Bean
	public DataExtractTimeUtils retailPriceExtractDataExtractTimeUtils(RetailPriceExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils retailPriceExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder retailPriceResponseBuilder(DataExtractTimeUtils retailPriceExtractDataExtractTimeUtils,
													  @Qualifier(value = "retailPriceBlobManagerJson") BlobManager retailPriceBlobManagerJson,
													  @Qualifier(value = "retailPriceBlobManagerZipped") BlobManager retailPriceBlobManagerZipped) {
		return new ResponseBuilder(retailPriceExtractDataExtractTimeUtils, retailPriceBlobManagerJson, retailPriceBlobManagerZipped);
	}

	@Bean
	public DataExtractStatusHelper retailPriceExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils retailPriceExtractDataExtractTimeUtils,
			ParallelExtractProcessingConfig parallelExtractProcessingConfig) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, retailPriceExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME, parallelExtractProcessingConfig);
	}

	@Bean
	public FailSafeProcessor retailPriceExtractFailSafeProcessor(RetailPriceExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper retailPriceExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper retailPriceExtractDataExtractStatusHelper,
			FailSafeProcessor retailPriceExtractFailSafeProcessor) {
		return new FailSafeDataExtractStatusHelper(retailPriceExtractDataExtractStatusHelper, retailPriceExtractFailSafeProcessor);
	}



}

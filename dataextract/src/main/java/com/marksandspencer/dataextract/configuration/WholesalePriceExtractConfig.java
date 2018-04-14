package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.service.PriceFilterPostProcessor;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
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

	@Bean("wholesalePriceBlobContextJson")
	public BlobContext wholesalePriceBlobContextJson(@Value("${storage.blob.resourceContext.wholesalePriceExtract.blobName}") final String blobName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.containerName}") final String containerName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.extractInterval}") final int extractInterval) {
		return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
	}

	@Bean("wholesalePriceBlobContextZipped")
	public BlobContext wholesalePriceBlobContextZipped(@Value("${storage.blob.resourceContext.wholesalePriceExtract.blobNameZipped}") final String blobName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.containerName}") final String containerName,
	                                                 @Value("${storage.blob.resourceContext.wholesalePriceExtract.extractInterval}") final int extractInterval) {
		return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
	}


	private int getAccessPolicyDuration(int extractInterval) {
		//We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
		return extractInterval + 1;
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
	public DataExtractorAsync<Price> wholesalePriceDataExtractorAsync(
			WholesalePriceRepository wholesalePriceRepository,
			@Qualifier(value = "wholesalePriceBlobManagerJson") BlobManager wholesalePriceBlobManagerJson,
			@Qualifier(value = "wholesalePriceBlobManagerZipped") BlobManager wholesalePriceBlobManagerZipped,
			ExtractUtility wholesalePriceExtractUtility,
			DataExtractStatusHelper wholesalePriceDataExtractStatusHelper,
			PriceProcessorHelper priceProcessorHelper,
			PriceFilterPostProcessor priceFilterPostProcessor) {
		return new DataExtractorAsync<>(wholesalePriceRepository, wholesalePriceBlobManagerJson, wholesalePriceBlobManagerZipped, wholesalePriceExtractUtility, wholesalePriceDataExtractStatusHelper, priceProcessorHelper, priceFilterPostProcessor);
	}

	@Bean
	public DataExtractService wholesalePriceDataExtractService(
			DataExtractStatusHelper wholesalePriceDataExtractStatusHelper,
			DataExtractorAsync wholesalePriceDataExtractorAsync) {
		return new DataExtractServiceImpl(wholesalePriceDataExtractStatusHelper, wholesalePriceDataExtractorAsync);
	}

	@Bean
	public ResponseBuilder wholesalePriceResponseBuilder(ExtractTimeUtils wholesalePriceExtractTimeUtils,
	                                                     @Qualifier(value = "wholesalePriceBlobManagerJson") BlobManager wholesalePriceBlobManagerJson,
	                                                     @Qualifier(value = "wholesalePriceBlobManagerZipped") BlobManager wholesalePriceBlobManagerZipped) {
		return new ResponseBuilder(wholesalePriceExtractTimeUtils, wholesalePriceBlobManagerJson, wholesalePriceBlobManagerZipped);
	}

}

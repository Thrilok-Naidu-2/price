package com.marksandspencer.dataextract.configuration;

<<<<<<< HEAD
/**
 * Created by c1987298 on 06/03/2018.
 */
public class RetailPriceExtractConfig {
=======
import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.service.PriceFilterPostProcessor;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.marksandspencer.utils.middleware")
public class RetailPriceExtractConfig {

	private static final String RETAIL_PRICE_TEMP_JSON_FILE_NAME = "retailprice.json";

	//This is a global name that needs to be unique across all services.
	public static final String RETAIL_PRICE_EXTRACT_STATUS_RECORD_NAME = "Retail";

	@Bean
	public BlobContext retailPriceBlobContext(@Value("${storage.blob.resourceContext.retailPriceExtract.blobName}") final String blobName,
											  @Value("${storage.blob.resourceContext.retailPriceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
											  @Value("${storage.blob.resourceContext.retailPriceExtract.containerName}") final String containerName,
											  @Value("${storage.blob.resourceContext.retailPriceExtract.extractInterval}") final int extractInterval) {
		return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
	}

	private int getAccessPolicyDuration(int extractInterval) {
		//We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
		return extractInterval + 1;
	}

	@Bean
	public BlobManager retailPriceBlobManager(CloudBlobService cloudBlobService, BlobContext retailPriceBlobContext) {
		return new BlobManager(cloudBlobService, retailPriceBlobContext);
	}

	@Bean
	public ExtractUtility retailPriceExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
		return new ExtractUtility(tempDir, RETAIL_PRICE_TEMP_JSON_FILE_NAME);
	}

	@Bean
	public ExtractTimeUtils retailPriceExtractTimeUtils(
			@Value("${storage.blob.resourceContext.retailPriceExtract.extractInterval}") int extractInterval,
			@Value("${storage.blob.resourceContext.retailPriceExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
		return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec);
	}

	@Bean
	public DataExtractStatusHelper retailPriceDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			ExtractTimeUtils retailPriceExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, retailPriceExtractTimeUtils, RETAIL_PRICE_EXTRACT_STATUS_RECORD_NAME);
	}

	@Bean
	public DataExtractorAsync<Price> retailPriceDataExtractorAsync(
			RetailPriceRepository retailPriceRepository,
			BlobManager retailPriceBlobManager,
			ExtractUtility retailPriceExtractUtility,
			DataExtractStatusHelper retailPriceDataExtractStatusHelper,
			PriceProcessorHelper priceProcessorHelper,
			PriceFilterPostProcessor priceFilterPostProcessor) {
		return new DataExtractorAsync<>(retailPriceRepository, retailPriceBlobManager, retailPriceExtractUtility, retailPriceDataExtractStatusHelper, priceProcessorHelper, priceFilterPostProcessor);
	}

	@Bean
	public DataExtractService retailPriceDataExtractService(
			DataExtractStatusHelper retailPriceDataExtractStatusHelper,
			DataExtractorAsync retailPriceDataExtractorAsync) {
		return new DataExtractServiceImpl(retailPriceDataExtractStatusHelper, retailPriceDataExtractorAsync);
	}

	@Bean
	public ResponseBuilder retailPriceResponseBuilder(ExtractTimeUtils retailPriceExtractTimeUtils, BlobManager retailPriceBlobManager) {
		return new ResponseBuilder(retailPriceExtractTimeUtils, retailPriceBlobManager);
	}

>>>>>>> f3b1ee03ee13c32895c1378839764390b6047dbd
}

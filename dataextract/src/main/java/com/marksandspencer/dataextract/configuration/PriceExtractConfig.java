package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.marksandspencer.utils.middleware")
public class PriceExtractConfig {

    private static final String TEMP_JSON_FILE_NAME = "price.json";

    @Bean
    public BlobContext priceBlobContext(@Value("${storage.blob.resourceContext.priceExtract.blobName}") final String blobName,
                                                   @Value("${storage.blob.resourceContext.priceExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                   @Value("${storage.blob.resourceContext.priceExtract.containerName}") final String containerName,
                                                   @Value("${storage.blob.resourceContext.priceExtract.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
        return extractInterval + 1;
    }

    @Bean
    public BlobManager priceBlobManager(CloudBlobService cloudBlobService, BlobContext priceBlobContext) {
        return new BlobManager(cloudBlobService, priceBlobContext);
    }

    @Bean
    public ExtractUtility priceExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
        return new ExtractUtility(tempDir, TEMP_JSON_FILE_NAME);
    }

    @Bean
    public ExtractTimeUtils priceExtractTimeUtils(
            @Value("${storage.blob.resourceContext.priceExtract.extractInterval}") int extractInterval,
            @Value("${storage.blob.resourceContext.priceExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
        return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec);
    }

    @Bean
    public DataExtractStatusHelper priceDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            ExtractTimeUtils priceExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, priceExtractTimeUtils, null);
    }

    @Bean
    public DataExtractorAsync<Price> priceDataExtractorAsync(
            RetailPriceRepository retailPriceRepository,
            WholesalePriceRepository wholesalePriceRepository,
            BlobManager priceBlobManager,
            ExtractUtility priceExtractUtility,
            DataExtractStatusHelper priceDataExtractStatusHelper,
            CacheLoader cacheLoader) {
        return new DataExtractorAsync<>(retailPriceRepository, wholesalePriceRepository, priceBlobManager, priceExtractUtility, priceDataExtractStatusHelper, cacheLoader);
    }

    @Bean
    public DataExtractService priceDataExtractService(
            DataExtractStatusHelper priceDataExtractStatusHelper,
            DataExtractorAsync priceDataExtractorAsync) {
        return new DataExtractServiceImpl(priceDataExtractStatusHelper, priceDataExtractorAsync);
    }

    @Bean
    public ResponseBuilder priceResponseBuilder(ExtractTimeUtils priceExtractTimeUtils, BlobManager priceBlobManager) {
        return new ResponseBuilder(priceExtractTimeUtils, priceBlobManager);
    }

}

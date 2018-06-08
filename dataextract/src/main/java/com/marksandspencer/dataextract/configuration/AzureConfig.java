package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.AzureService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.AzureServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AzureConfig {

    private static final String TEMP_FILE_PREFIX = "azure_";

    public static final String EXTRACT_STATUS_RECORD_NAME = "azureCall";

    @Bean("azureBlobContextJson")
    public DataExtractBlobContext retailPriceBlobContextJson(@Value("${storage.blob.resourceContext.azureExtract.blobName}") final String blobName,
                                                             @Value("${storage.blob.resourceContext.azureExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                             @Value("${storage.blob.resourceContext.azureExtract.containerName}") final String containerName,
                                                             RetailPriceExtractProcessingConfig processingConfig) {
        return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
    }

    @Bean("azureBlobContextZipped")
    public DataExtractBlobContext retailPriceBlobContextZipped(@Value("${storage.blob.resourceContext.azureExtract.blobNameZipped}") final String blobName,
                                                               @Value("${storage.blob.resourceContext.azureExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                               @Value("${storage.blob.resourceContext.azureExtract.containerName}") final String containerName,
                                                               RetailPriceExtractProcessingConfig processingConfig) {
        return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
    }

    @Bean("azureBlobManagerJson")
    public BlobManager azureBlobManagerJson(CloudBlobService cloudBlobService, @Qualifier(value = "azureBlobContextJson") BlobContext azureBlobContextJson) {
        return new BlobManager(cloudBlobService, azureBlobContextJson);
    }

    @Bean("azureBlobManagerZipped")
    public BlobManager azureBlobManagerZipped(CloudBlobService cloudBlobService, @Qualifier(value = "azureBlobContextZipped") BlobContext azureBlobContextZipped) {
        return new BlobManager(cloudBlobService, azureBlobContextZipped);
    }

    @Bean
    public DataExtractTimeUtils azureExtractDataExtractTimeUtils(AzureProcessingConfig processingConfig) {
        return new DataExtractTimeUtils(processingConfig);
    }

    @Bean
    public DataExtractUtils azureExtractDataExtractUtils() {
        return new DataExtractUtils(TEMP_FILE_PREFIX);
    }

    @Bean
    public ResponseBuilder azureResponseBuilder(DataExtractTimeUtils azureExtractDataExtractTimeUtils,
                                                      @Qualifier(value = "azureBlobManagerJson") BlobManager azureBlobManagerJson,
                                                      @Qualifier(value = "azureBlobManagerZipped") BlobManager azureBlobManagerZipped) {
        return new ResponseBuilder(azureExtractDataExtractTimeUtils, azureBlobManagerJson, azureBlobManagerZipped);
    }

    @Bean
    public DataExtractStatusHelper azureExtractDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            DataExtractTimeUtils azureExtractDataExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, azureExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public AzureService azureExtractDataExtractService(
            DataExtractStatusHelper azureExtractDataExtractStatusHelper) {
        return new AzureServiceImpl(azureExtractDataExtractStatusHelper);
    }
}

package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.AciService;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.ParallelDataextractServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AzureConfig {

    private static final String TEMP_FILE_PREFIX = "parallelprice_";

    public static final String EXTRACT_STATUS_RECORD_NAME = "parallelPriceList";

    @Bean("azureBlobContextJson")
    public DataExtractBlobContext retailPriceBlobContextJson(@Value("${storage.blob.resourceContext.parallelExtract.blobName}") final String blobName,
                                                             @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                             @Value("${storage.blob.resourceContext.parallelExtract.containerName}") final String containerName,
                                                             final RetailPriceExtractProcessingConfig processingConfig) {
        return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
    }

    @Bean("azureBlobContextZipped")
    public DataExtractBlobContext retailPriceBlobContextZipped(@Value("${storage.blob.resourceContext.parallelExtract.blobNameZipped}") final String blobName,
                                                               @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                               @Value("${storage.blob.resourceContext.parallelExtract.containerName}") final String containerName,
                                                               final RetailPriceExtractProcessingConfig processingConfig) {
        return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
    }

    @Bean("azureBlobManagerJson")
    public BlobManager azureBlobManagerJson(final CloudBlobService cloudBlobService, @Qualifier(value = "azureBlobContextJson") final BlobContext azureBlobContextJson) {
        return new BlobManager(cloudBlobService, azureBlobContextJson);
    }

    @Bean("azureBlobManagerZipped")
    public BlobManager azureBlobManagerZipped(final CloudBlobService cloudBlobService, @Qualifier(value = "azureBlobContextZipped") final BlobContext azureBlobContextZipped) {
        return new BlobManager(cloudBlobService, azureBlobContextZipped);
    }

    @Bean
    public DataExtractTimeUtils azureExtractDataExtractTimeUtils(final AzureProcessingConfig processingConfig) {
        return new DataExtractTimeUtils(processingConfig);
    }

    @Bean
    public DataExtractUtils azureExtractDataExtractUtils() {
        return new DataExtractUtils(TEMP_FILE_PREFIX);
    }

    @Bean
    public ResponseBuilder azureResponseBuilder(final DataExtractTimeUtils azureExtractDataExtractTimeUtils,
                                                      @Qualifier(value = "azureBlobManagerJson") final BlobManager azureBlobManagerJson,
                                                      @Qualifier(value = "azureBlobManagerZipped") final BlobManager azureBlobManagerZipped) {
        return new ResponseBuilder(azureExtractDataExtractTimeUtils, azureBlobManagerJson, azureBlobManagerZipped);
    }

    @Bean
    public DataExtractStatusHelper azureExtractDataExtractStatusHelper(
            final DataExtractStatusRepository dataExtractStatusRepository,
            final DataExtractTimeUtils azureExtractDataExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, azureExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public AciService aciService() {
        return new AciService();
    }

    @Bean
    public ParallelDataextractService parallelDataextractService(
            final DataExtractStatusHelper azureExtractDataExtractStatusHelper, final AciService aciService, final AzureParameters azureParameters) {
        return new ParallelDataextractServiceImpl(azureExtractDataExtractStatusHelper, aciService, azureParameters);
    }

    @Bean
    public AzureParameters azureParameters(@Value("${azure.containerinstance.client}") final String clientId, @Value("${azure.containerinstance.tenantId}") final String tenantId,
                                           @Value("${azure.containerinstance.secret}") final String secret,  @Value("${azure.containerinstance.subscriptionId}") final String subscriptionId,
                                           @Value("${azure.containerinstance.resourceGroupName}") final  String resourceGroupName, @Value("${azure.containerinstance.aciName}") final String aciName,
                                           @Value("${azure.containerinstance.imageName}") final String imageName, @Value("${azure.containerinstance.imageRegistryUrl}") final String imageRegistryUrl,
                                           @Value("${azure.containerinstance.imageRegistryUserId}") final String imageRegistryUserId, @Value("${azure.containerinstance.imageRegistryPassword}") final String imageRegistryPassword) {
        return new AzureParameters(clientId, tenantId, secret, subscriptionId, resourceGroupName, aciName, imageName , imageRegistryUrl , imageRegistryUserId , imageRegistryPassword );
    }
}

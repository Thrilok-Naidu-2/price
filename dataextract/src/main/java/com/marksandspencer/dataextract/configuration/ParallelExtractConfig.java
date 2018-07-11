package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.AciHelper;
import com.marksandspencer.dataextract.service.AciService;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.ParallelDataextractServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ParallelExtractConfig {

    private static final String TEMP_FILE_PREFIX = "parallelprice_";

    public static final String EXTRACT_STATUS_RECORD_NAME = "parallelPriceList";

    @Bean
    public DataExtractTimeUtils parallelExtractDataExtractTimeUtils(final ParallelExtractProcessingConfig processingConfig) {
        return new DataExtractTimeUtils(processingConfig);
    }

    @Bean
    public DataExtractUtils parallelExtractDataExtractUtils() {
        return new DataExtractUtils(TEMP_FILE_PREFIX);
    }

    @Bean
    public ResponseBuilder parallelExtractResponseBuilder(@Qualifier("parallelExtractDataExtractTimeUtils") final DataExtractTimeUtils parallelExtractDataExtractTimeUtils) {
        return new ResponseBuilder(parallelExtractDataExtractTimeUtils, null, null);
    }

    @Bean
    public DataExtractStatusHelper parallelExtractDataExtractStatusHelper(
            final DataExtractStatusRepository dataExtractStatusRepository,
            @Qualifier ("parallelExtractDataExtractTimeUtils") final DataExtractTimeUtils parallelExtractDataExtractUtils) {
        return new DataExtractStatusHelper(dataExtractStatusRepository, parallelExtractDataExtractUtils , EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public AciService aciService() {
        return new AciService();
    }

    @Bean
    public ParallelPriceQueryHelper parallelPriceQueryHelper() {
        return new ParallelPriceQueryHelper();
    }

    @Bean
    public AciHelper aciHelper(@Qualifier("parallelExtractDataExtractStatusHelper") final DataExtractStatusHelper parallelExtractDataExtractStatusHelper) {
        return new AciHelper(parallelExtractDataExtractStatusHelper);
    }

    @Bean
    public ParallelDataextractService parallelDataextractService(
            @Qualifier("parallelExtractDataExtractStatusHelper") final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
            final AciService aciService, final AzureParameters azureParameters,
            final AciHelper aciHelper) {
        return new ParallelDataextractServiceImpl(parallelExtractDataExtractStatusHelper, aciService, azureParameters , aciHelper);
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

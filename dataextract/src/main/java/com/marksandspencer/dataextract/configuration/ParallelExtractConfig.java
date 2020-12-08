package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.dataextract.helper.PriceRequestBuilder;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.AciHelper;
import com.marksandspencer.dataextract.service.AciService;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import com.marksandspencer.dataextract.service.impl.ParallelDataextractServiceImpl;
import com.marksandspencer.utils.serverless.domain.ContainerResource;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.helper.KubernetesHelper;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class ParallelExtractConfig {

    @Value("${price.numberOfThreads}")
    private int numberOfThreads;

    public static final String EXTRACT_STATUS_RECORD_NAME = "parallelPriceList";

    @Bean
    public DataExtractTimeUtils parallelExtractDataExtractTimeUtils(final ParallelExtractProcessingConfig processingConfig) {
        return new DataExtractTimeUtils(processingConfig);
    }

    @Bean
    public Executor executorService() {
        Executor executor = Executors.newFixedThreadPool(numberOfThreads);
        return executor;
    }


    @Bean
    public ResponseBuilder parallelExtractResponseBuilder(@Qualifier("parallelExtractDataExtractTimeUtils") final DataExtractTimeUtils parallelExtractDataExtractTimeUtils,
                                                          ParallelDataExtractUtils parallelDataExtractUtils) {
        return new ResponseBuilder(parallelExtractDataExtractTimeUtils, parallelDataExtractUtils, null, null);
    }

    @Bean
    public DataExtractStatusHelper parallelExtractDataExtractStatusHelper(
            final DataExtractStatusRepository dataExtractStatusRepository,
            @Qualifier ("parallelExtractDataExtractTimeUtils") final DataExtractTimeUtils parallelExtractDataExtractUtils,
            final ParallelExtractProcessingConfig parallelExtractProcessingConfig) {
        return new DataExtractStatusHelper(dataExtractStatusRepository, parallelExtractDataExtractUtils , EXTRACT_STATUS_RECORD_NAME, parallelExtractProcessingConfig);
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
    public PriceRequestBuilder priceRequestBuilder(ParallelPriceQueryHelper parallelPriceQueryHelper, PriceProcessorHelper priceProcessorHelper) {
        return new PriceRequestBuilder(parallelPriceQueryHelper, priceProcessorHelper);
    }

    // need to decomission this class after kube pod deployment works smoothly
    @Bean
    public AciHelper aciHelper(final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
                               final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                               final EventHubConfig eventHubConfig,
                               final ParallelDataExtractUtils parallelDataExtractUtils) {
        return new AciHelper(parallelExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, parallelDataExtractUtils);
    }

    @Bean
    public ParallelDataextractService parallelDataextractService(
            @Qualifier("parallelExtractDataExtractStatusHelper") final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
            final AciService aciService, final AzureParameters azureParameters, final AciHelper aciHelper, final KubernetesPodService kubernetesPodService,
            final DataExtractHelper dataExtractHelper, final KubernetesParameters kubernetesParameters, final Executor executorService) {
        return new ParallelDataextractServiceImpl(parallelExtractDataExtractStatusHelper, aciService, azureParameters , aciHelper, kubernetesPodService, dataExtractHelper,
                kubernetesParameters, executorService);
    }

    // need to decomission this class after kube pod deployment works smoothly
    @Bean
    public AzureParameters azureParameters(@Value("${azure.containerinstance.client}") final String clientId, @Value("${azure.containerinstance.tenantId}") final String tenantId,
                                           @Value("${azure.containerinstance.secret}") final String secret,  @Value("${azure.containerinstance.subscriptionId}") final String subscriptionId,
                                           @Value("${azure.containerinstance.resourceGroupName}") final  String resourceGroupName, @Value("${azure.containerinstance.aciName}") final String aciName,
                                           @Value("${azure.containerinstance.imageName}") final String imageName, @Value("${azure.containerinstance.imageRegistryUrl}") final String imageRegistryUrl,
                                           @Value("${azure.containerinstance.imageRegistryUserId}") final String imageRegistryUserId, @Value("${azure.containerinstance.imageRegistryPassword}") final String imageRegistryPassword) {
        return new AzureParameters(clientId, tenantId, secret, subscriptionId, resourceGroupName, aciName, imageName , imageRegistryUrl , imageRegistryUserId , imageRegistryPassword );
    }

    @Bean
    public ContainerResource resourceRequest(@Value("${dataextract.kubernetes.resourceRequest.cpu:1}") final String resourceRequestCpu, @Value("${dataextract.kubernetes.resourceRequest.memory:1Gi}") final String resourceRequestMemory) {
        return new ContainerResource(resourceRequestCpu, resourceRequestMemory);
    }

    @Bean
    public ContainerResource resourceLimit(@Value("${dataextract.kubernetes.resourceLimit.cpu:2}") final String resourceLimitCpu, @Value("${dataextract.kubernetes.resourceLimit.memory:3Gi}") final String resourceLimitMemory) {
        return new ContainerResource(resourceLimitCpu, resourceLimitMemory);
    }

    @Bean
    public KubernetesParameters kubernetesParameters(@Value("${dataextract.kubernetes.configFileName}") final String configFileName, @Value("${dataextract.kubernetes.podName}") final String podName,
                                                     @Value("${dataextract.kubernetes.namespace}") final String namespace, @Value("${dataextract.kubernetes.service}") final String service,
                                                     @Value("${dataextract.kubernetes.image}") final String image, @Value("${dataextract.kubernetes.configFileLocation}") final String configFileLocation,
                                                     final ContainerResource resourceRequest, final ContainerResource resourceLimit) {
        return new KubernetesParameters(configFileName, podName, namespace, service, image, configFileLocation, resourceRequest, resourceLimit, null);
    }

    @Bean
    public KubernetesPodService kubernetesPodService(final KubernetesHelper kubernetesHelper) {
        return new KubernetesPodService(kubernetesHelper);
    }

    @Bean
    public KubernetesHelper kubernetesHelper() {
        return new KubernetesHelper();
    }

    @Bean
    public DataExtractHelper dataExtractHelper(final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
                                       final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                                       final EventHubConfig eventHubConfig,
                                       final ParallelDataExtractUtils parallelDataExtractUtils,
                                        KafkaConfig kafkaConfig) {
        return new DataExtractHelper(parallelExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, parallelDataExtractUtils, kafkaConfig);
    }
}

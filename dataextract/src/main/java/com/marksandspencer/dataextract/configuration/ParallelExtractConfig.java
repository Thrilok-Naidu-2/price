package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.service.impl.ParallelDataextractServiceImpl;
import com.marksandspencer.utils.serverless.domain.ContainerResource;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.domain.SecurityContext;
import com.marksandspencer.utils.serverless.domain.Toleration;
import com.marksandspencer.utils.serverless.helper.KubernetesHelper;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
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
            @Qualifier("parallelExtractDataExtractTimeUtils") final DataExtractTimeUtils parallelExtractDataExtractUtils,
            final ParallelExtractProcessingConfig parallelExtractProcessingConfig) {
        return new DataExtractStatusHelper(dataExtractStatusRepository, parallelExtractDataExtractUtils, EXTRACT_STATUS_RECORD_NAME, parallelExtractProcessingConfig);
    }

    @Bean
    public ParallelPriceQueryHelper parallelPriceQueryHelper() {
        return new ParallelPriceQueryHelper();
    }

    @Bean
    public ContainerResource resourceRequest(@Value("${dataextract.kubernetes.resourceRequest.cpu:1}") final String resourceRequestCpu, @Value("${dataextract.kubernetes.resourceRequest.memory:1Gi}") final String resourceRequestMemory) {
        return new ContainerResource(resourceRequestCpu, resourceRequestMemory);
    }

    @Bean
    public ContainerResource resourceLimit(@Value("${dataextract.kubernetes.resourceLimit.cpu:2}") final String resourceLimitCpu, @Value("${dataextract.kubernetes.resourceLimit.memory:5Gi}") final String resourceLimitMemory) {
        return new ContainerResource(resourceLimitCpu, resourceLimitMemory);
    }

    @Bean
    public SecurityContext securityContext(@Value("${dataextract.kubernetes.setSecurityContext.runAsNonRoot:true}") final boolean runAsNonRoot, @Value("${dataextract.kubernetes.setSecurityContext.runAsUser:5128}") final Long runAsUser ) {
        SecurityContext securityContext = new SecurityContext();
        securityContext.setRunAsNonRoot(runAsNonRoot);
        securityContext.setRunAsUser(runAsUser);
        return securityContext;
    }

    @Bean
    public List<Toleration> tolerations(@Value("${dataextract.kubernetes.podToleration.key:}") final String key, @Value("${dataextract.kubernetes.podToleration.value:}") final String value,
                                        @Value("${dataextract.kubernetes.podToleration.operator:}") final String operator, @Value("${dataextract.kubernetes.podToleration.effect:}") final String effect) {
        List<Toleration> tolerationList = new ArrayList<>();
        if (!key.isEmpty() && !value.isEmpty() && !operator.isEmpty() && !effect.isEmpty()) {
            Toleration toleration = new Toleration();
            toleration.setKey(key);
            toleration.setValue(value);
            toleration.setOperator(toleration.getOperator());
            toleration.setEffect(effect);
            tolerationList.add(toleration);
        }
        return tolerationList;
    }

    @Bean
    public Map<String, String> nodeSelector(@Value("${dataextract.kubernetes.nodeSelector.key:}") final String key, @Value("${dataextract.kubernetes.nodeSelector.value:}") final String value) {
        Map<String, String> nodeSelector = new HashMap<>();
        if (!key.isEmpty() && !value.isEmpty()) {
            nodeSelector.put(key, value);
        }
        return nodeSelector;
    }

    @Bean
    public ParallelDataextractService parallelDataextractService(
            @Qualifier("parallelExtractDataExtractStatusHelper") final DataExtractStatusHelper parallelExtractDataExtractStatusHelper,
            final KubernetesPodService kubernetesPodService, final DataExtractHelper dataExtractHelper, final KubernetesParameters kubernetesParameters,
            final Executor executorService) {
        return new ParallelDataextractServiceImpl(parallelExtractDataExtractStatusHelper,
                kubernetesPodService, dataExtractHelper, kubernetesParameters, executorService);
    }

    @Bean
    public KubernetesParameters kubernetesParameters(@Value("${dataextract.kubernetes.configFileName}") final String configFileName, @Value("${dataextract.kubernetes.podName}") final String podName,
                                                     @Value("${dataextract.kubernetes.namespace}") final String namespace, @Value("${dataextract.kubernetes.service}") final String service,
                                                     @Value("${dataextract.kubernetes.image}") final String image, @Value("${dataextract.kubernetes.imagePullSecrets}") final String imagePullSecrets,
                                                     @Value("${dataextract.kubernetes.configFileLocation}") final String configFileLocation,
                                                     final ContainerResource resourceRequest, final ContainerResource resourceLimit, final SecurityContext securityContext,
                                                     final Map<String, String> nodeSelector, final List<Toleration> tolerations) {
        String[] imagePullSecretsArray = StringUtils.split(imagePullSecrets, ",");
        return new KubernetesParameters(configFileName, podName, namespace, service, image, Arrays.asList(imagePullSecretsArray), configFileLocation, resourceRequest, resourceLimit,  securityContext, nodeSelector, tolerations);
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

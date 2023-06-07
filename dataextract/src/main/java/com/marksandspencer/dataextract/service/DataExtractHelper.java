package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

import static com.marksandspencer.utils.logging.LoggingConstants.SELECTED_MDC_KEYS_FOR_THREADS;

public class DataExtractHelper {

    private  DataExtractStatusHelper statusHelper;

    private BlobAccountConfig blobAccountConfig;

    private DatabaseConfig databaseConfig;

    private EventHubConfig eventHubConfig;

    private ParallelDataExtractUtils parallelDataExtractUtils;

    @Resource(name = "collections")
    private Map<PriceEnums.Group, String> collections;

    private KafkaConfig kafkaConfig;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig, final EventHubConfig eventHubConfig,
                             final ParallelDataExtractUtils parallelDataExtractUtils, KafkaConfig kafkaConfig) {
        this.statusHelper = statusHelper ;
        this.blobAccountConfig = blobAccountConfig;
        this.databaseConfig = databaseConfig;
        this.eventHubConfig = eventHubConfig;
        this.parallelDataExtractUtils = parallelDataExtractUtils;
        this.kafkaConfig = kafkaConfig;
    }

    /** Creates DataExtractVariables and populates environment variable to be passed to k8s pod.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return DataExtractVariables
     */
    public DynamicPodAppProperties populateDataExtractVariables(final PriceRequest priceRequest, final String statusId, final String transactionIdKey, final String transactionId) {
        final DynamicPodAppProperties dynamicPodAppProperties = new DynamicPodAppProperties();
        dynamicPodAppProperties.setEnvironmentVariables(populateDataExtractEnvironmentVariables(priceRequest, statusId, transactionIdKey, transactionId));
        return dynamicPodAppProperties;
    }

    /** Populates a map of Kubernetes Pod environment variable.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return Map of K8s Enviroment variable.
     */
    public Map<String, String> populateDataExtractEnvironmentVariables(final PriceRequest priceRequest , final String statusId, final String transactionIdKey, final String transactionId) {
        final Map<String, String> kubeEnvironmentVariable = new HashMap<>();
        final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(priceRequest.getUrl());
        final String collectionName = getCollection(priceRequest.getGroup());
        kubeEnvironmentVariable.put("username", databaseConfig.getDbUsername());
        kubeEnvironmentVariable.put("password", databaseConfig.getDbPassword());
        kubeEnvironmentVariable.put("database", databaseConfig.getDbName());
        kubeEnvironmentVariable.put("host", databaseConfig.getClusterUrl());
        kubeEnvironmentVariable.put("replicaSet", databaseConfig.getReplicaSet());
        kubeEnvironmentVariable.put("maxConnectionIdleTimeInMs", String.valueOf(databaseConfig.getMaxConnectionIdleTimeInMs()));
        kubeEnvironmentVariable.put("collection", collectionName);
        kubeEnvironmentVariable.put("dataExtractStatusCollection", databaseConfig.getDataExtractStatusCollectionName());

        kubeEnvironmentVariable.put("accountName", blobAccountConfig.getAccountName());
        kubeEnvironmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
        kubeEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );
        kubeEnvironmentVariable.put("containerName", blobAccountConfig.getContainerName());
        kubeEnvironmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName());
        kubeEnvironmentVariable.put("accessExpiryInHours", blobAccountConfig.getExtractIntervalMap().containsKey(priceRequest.getExtractName()) ? blobAccountConfig.getExtractIntervalMap().get(priceRequest.getExtractName()) : blobAccountConfig.getAccessExpiryInHours());
        kubeEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
        kubeEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
        kubeEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
        kubeEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());
        kubeEnvironmentVariable.put("blobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName()));
        kubeEnvironmentVariable.put("zippedBlobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName()));
        kubeEnvironmentVariable.put("sizeTolerance", parallelDataExtractUtils.getSizeTolerance());

//        kubeEnvironmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
//        kubeEnvironmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
//        kubeEnvironmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
//        kubeEnvironmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
//        kubeEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());
        kubeEnvironmentVariable.put("loggingAppName", "price-dataextract-function-app");
        kubeEnvironmentVariable.put("statusId", statusId);

        kubeEnvironmentVariable.put(SELECTED_MDC_KEYS_FOR_THREADS, transactionIdKey);
        kubeEnvironmentVariable.put(transactionIdKey, transactionId);

        kubeEnvironmentVariable.put("query", priceRequest.getDbQuery());
        kubeEnvironmentVariable.put("allowDiskUse", priceRequest.getAllowDiskUse());

        kubeEnvironmentVariable.put("bootstrapServers", kafkaConfig.getBootstrapServer());
        kubeEnvironmentVariable.put("maxRequestSize", kafkaConfig.getMaxRequestSize());
        kubeEnvironmentVariable.put("acknowledgement", kafkaConfig.getAcknowledgement());
        kubeEnvironmentVariable.put("concurrency", kafkaConfig.getConcurrency());
        kubeEnvironmentVariable.put("topic", kafkaConfig.getEventsTopic());
        kubeEnvironmentVariable.put("securityProtocol", kafkaConfig.getSecurityProtocol());
        kubeEnvironmentVariable.put("saslMechanism", kafkaConfig.getSaslMechanism());
        kubeEnvironmentVariable.put("jaasConfig", kafkaConfig.getJaasConfig());

        return kubeEnvironmentVariable;
    }

    private String getCollection(final PriceEnums.Group group) {
        final String collection = collections.get(group);
        if (collection == null) {
            throw new RuntimeException("Collection for group " + group.toString() + " could not be found.");
        } else {
            return collection;
        }
    }
}

package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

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

    /** Creates AciVariables and populates environment variable to be passed to aci.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return AciVariables
     */
    public DataExtractVariables populateDataExtractVariables(final PriceRequest priceRequest, final String statusId, final String transactionId) {
        final DataExtractVariables dxVariables = new DataExtractVariables();
        dxVariables.setEnvironmentVariables(populateDataExtractEnvironmentVariables(priceRequest, statusId, transactionId));
        return dxVariables;
    }

    /** Populates a map of Azure Container Instance environment variable.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return Map of Aci Enviroment variable.
     */
    public Map<String, String> populateDataExtractEnvironmentVariables(final PriceRequest priceRequest , final String statusId, final String transactionId) {
        final Map<String, String> aciEnvironmentVariable = new HashMap<>();
        final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(priceRequest.getUrl());
        final String collectionName = getCollection(priceRequest.getGroup());
        aciEnvironmentVariable.put("username", databaseConfig.getDbUsername());
        aciEnvironmentVariable.put("password", databaseConfig.getDbPassword());
        aciEnvironmentVariable.put("database", databaseConfig.getDbName());
        aciEnvironmentVariable.put("host", databaseConfig.getClusterUrl());
        aciEnvironmentVariable.put("collection", collectionName);
        aciEnvironmentVariable.put("replicaSet", databaseConfig.getReplicaSet());
        aciEnvironmentVariable.put("accountName", blobAccountConfig.getAccountName());
        aciEnvironmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
        aciEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );
        aciEnvironmentVariable.put("containerName", blobAccountConfig.getContainerName());
        aciEnvironmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName());
        aciEnvironmentVariable.put("accessExpiryInHours", blobAccountConfig.getExtractIntervalMap().containsKey(priceRequest.getExtractName()) ? blobAccountConfig.getExtractIntervalMap().get(priceRequest.getExtractName()) : blobAccountConfig.getAccessExpiryInHours());
        aciEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
        aciEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
        aciEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
        aciEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());
        aciEnvironmentVariable.put("blobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName()));
        aciEnvironmentVariable.put("zippedBlobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName()));
        aciEnvironmentVariable.put("sizeTolerance", parallelDataExtractUtils.getSizeTolerance());

        aciEnvironmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
        aciEnvironmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
        aciEnvironmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
        aciEnvironmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
        aciEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());

        aciEnvironmentVariable.put("statusId", statusId);
        aciEnvironmentVariable.put("transactionId", transactionId);
        logger.info("dex_transactionId : {}", transactionId);
        aciEnvironmentVariable.put("query", priceRequest.getDbQuery());
        aciEnvironmentVariable.put("allowDiskUse", priceRequest.getAllowDiskUse());

        aciEnvironmentVariable.put("bootstrapServers", kafkaConfig.getBootstrapServer());
        aciEnvironmentVariable.put("maxRequestSize", kafkaConfig.getMaxRequestSize());
        aciEnvironmentVariable.put("acknowledgement", kafkaConfig.getAcknowledgement());
        aciEnvironmentVariable.put("concurrency", kafkaConfig.getConcurrency());
        aciEnvironmentVariable.put("topic", kafkaConfig.getEventsTopic());

        return aciEnvironmentVariable;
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

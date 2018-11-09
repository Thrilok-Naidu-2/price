package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// need to decomission this class after kube pod deployment works smoothly
public class AciHelper {

    private  DataExtractStatusHelper statusHelper;

    private BlobAccountConfig blobAccountConfig;

    private DatabaseConfig databaseConfig;

    private EventHubConfig eventHubConfig;

    private ParallelDataExtractUtils parallelDataExtractUtils;

    @Resource(name = "collections")
    private Map<PriceEnums.Group, String> collections;

    private AciVariables aciVariables;

    public AciHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig, final EventHubConfig eventHubConfig,
                     final ParallelDataExtractUtils parallelDataExtractUtils) {
        this.statusHelper = statusHelper ;
        this.blobAccountConfig = blobAccountConfig;
        this.databaseConfig = databaseConfig;
        this.eventHubConfig = eventHubConfig;
        this.parallelDataExtractUtils = parallelDataExtractUtils;
        this.statusHelper.setAciHelper(this);
    }

    /** Creates AciVariables and populates environment variable to be passed to aci.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return AciVariables
     */
    public AciVariables populateAciVariables(final PriceRequest priceRequest, final String statusId) {

        if (aciVariables == null) {
            createNewAciVariableObjectWithNewTransactionId();
        }

        aciVariables.getEnvironmentVariables().putAll(populateAciEnvironmentVariables(priceRequest, statusId));
        return aciVariables;
    }

    public AciVariables createNewAciVariableObjectWithNewTransactionId() {
        aciVariables = new AciVariables();
        final Map<String, String> aciEnvironmentVariable = new HashMap<>();
        aciEnvironmentVariable.put("transactionId", UUID.randomUUID().toString());
        aciVariables.setEnvironmentVariables(aciEnvironmentVariable);
        return aciVariables;
    }

    /** Populates a map of Azure Container Instance environment variable.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return Map of Aci Enviroment variable.
     */
    public Map<String, String> populateAciEnvironmentVariables(final PriceRequest priceRequest , final String statusId) {
        final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(priceRequest.getUrl());
        final String collectionName = getCollection(priceRequest.getGroup());
        final Map<String, String> aciEnvironmentVariable = new HashMap<>();

        aciEnvironmentVariable.put("collection", collectionName);

        aciEnvironmentVariable.put("value", "test");

        aciEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );

        aciEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );

        aciEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());
        aciEnvironmentVariable.put("blobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName()));
        aciEnvironmentVariable.put("zippedBlobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName()));

        aciEnvironmentVariable.put("statusId", statusId);
        aciEnvironmentVariable.put("query", priceRequest.getDbQuery());
        aciEnvironmentVariable.put("allowDiskUse", priceRequest.getAllowDiskUse());

        aciEnvironmentVariable.put("username", databaseConfig.getDbUsername());
        aciEnvironmentVariable.put("password", databaseConfig.getDbPassword());
        aciEnvironmentVariable.put("database", databaseConfig.getDbName());
        aciEnvironmentVariable.put("host", databaseConfig.getClusterUrl());

        aciEnvironmentVariable.put("accountName", blobAccountConfig.getAccountName());
        aciEnvironmentVariable.put("accountKey", blobAccountConfig.getAccountKey());

        aciEnvironmentVariable.put("containerName", blobAccountConfig.getContainerName());
        aciEnvironmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName());
        aciEnvironmentVariable.put("accessExpiryInHours", blobAccountConfig.getAccessExpiryInHours());

        aciEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
        aciEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());

        aciEnvironmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
        aciEnvironmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
        aciEnvironmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
        aciEnvironmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
        aciEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());

        return aciEnvironmentVariable;
    }

    public AciVariables getAciVariables() {
        return aciVariables;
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

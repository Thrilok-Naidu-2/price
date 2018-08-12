package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;


public class AciHelper {

    private  DataExtractStatusHelper statusHelper;


    @Resource(name = "collections")
    private Map<PriceEnums.Group, String> collections;

    @Value("${spring.data.mongodb.username:#{null}}")
    private String dbUsername;

    @Value("${spring.data.mongodb.password:#{null}}")
    private String dbPassword;

    @Value("${spring.data.mongodb.database}")
    private String dbName;

    @Value("${spring.data.mongodb.host}")
    private String host;

    @Value("${spring.data.mongodb.customClusterUrl:#{null}}")
    private String clusterUrl;

    @Value("${storage.blob.account.defaultEndPointProtocol}")
    private String defaultEndPoint;

    @Value("${storage.blob.account.accountName}")
    private String accountName;

    @Value("${storage.blob.account.accountKey}")
    private String accountKey;

    @Value("${storage.blob.account.endPointSuffix}")
    private String endPointSuffix;

    @Value("${storage.blob.resourceContext.parallelExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}")
    private String storageAccessPolicyName;

    private String accessExpiryInHours = "4";

    public AciHelper(final DataExtractStatusHelper statusHelper) {
        this.statusHelper = statusHelper ;
    }

    /** Creates AciVariables and populates environment variable to be passed to aci.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return AciVariables
     */
    public AciVariables populateAciVariables(final PriceRequest priceRequest, final String statusId) {
        final AciVariables aciVariables = new AciVariables();
        aciVariables.setEnvironmentVariables(populateAciEnvironmentVariables(priceRequest, statusId));
        return aciVariables;
    }


    /** Populates a map of Azure Container Instance environment variable.
     * @param priceRequest Input pricerequest.
     * @param statusId MongoId of parallel price dataextractstatus.
     * @return Map of Aci Enviroment variable.
     */
    public Map<String, String> populateAciEnvironmentVariables(final PriceRequest priceRequest , final String statusId) {
        final Map<String, String> aciEnvironmentVariable = new HashMap<>();
        final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(priceRequest.getUrl());
        final String collectionName = getCollection(priceRequest.getGroup());
        aciEnvironmentVariable.put("username", dbUsername);
        aciEnvironmentVariable.put("password", dbPassword);
        aciEnvironmentVariable.put("database", dbName);
        aciEnvironmentVariable.put("host", clusterUrl);
        aciEnvironmentVariable.put("collection", collectionName);
        aciEnvironmentVariable.put("accountName", accountName);
        aciEnvironmentVariable.put("accountKey", accountKey);
        aciEnvironmentVariable.put("endPointSuffix", collectionName);
        aciEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );
        aciEnvironmentVariable.put("containerName", containerName);
        aciEnvironmentVariable.put("storageAccessPolicyName", storageAccessPolicyName);
        aciEnvironmentVariable.put("accessExpiryInHours", accessExpiryInHours);
        aciEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
        aciEnvironmentVariable.put("defaultEndPoint", defaultEndPoint);
        aciEnvironmentVariable.put("endPointSuffix", endPointSuffix);
        aciEnvironmentVariable.put("statusId", statusId);
        aciEnvironmentVariable.put("query", priceRequest.getDbQuery());
        aciEnvironmentVariable.put("allowDiskUse", priceRequest.getAllowDiskUse());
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

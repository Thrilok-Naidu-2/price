package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.AciService;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class ParallelDataextractServiceImpl implements ParallelDataextractService {

    private final DataExtractStatusHelper statusHelper;

    private final AciService aciService;

    private final AzureParameters azureParameters;

    @Value("${spring.data.mongodb.retailCollectionName}")
    private String retailCollectionName;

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

    @Value("${storage.blob.resourceContext.parallelExtract.blobName}")
    private String blobName;

    @Value("${storage.blob.resourceContext.parallelExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}")
    private String storageAccessPolicyName;

    private String accessExpiryInHours = "4";

    @Value("${storage.blob.resourceContext.parallelExtract.blobNameZipped}")
    private String zippedBlobName;

    private DataExtractStatus dataExtractStatus;

    Logger logger = LoggerFactory.getLogger(ParallelDataextractServiceImpl.class);

    public ParallelDataextractServiceImpl(final DataExtractStatusHelper statusHelper, final AciService aciService, final AzureParameters azureParameters) {
        this.statusHelper = statusHelper;
        this.aciService = aciService;
        this.azureParameters = azureParameters;
    }

    @Override
    public DataExtractStatus extractData(final String priceListId) {

        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(getUrl(priceListId));
        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtractBySalesOrg(priceListId);

        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }
        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtractBySalesOrg(final String priceList) {
        dataExtractStatus = statusHelper.setExtractionStatusAzure(STARTED, getUrl( priceList));
        logger.info("Starting azure client");
        final AciVariables aciVariables = createAciVariables(priceList, dataExtractStatus.getId());
        aciService.startAciContainer(aciVariables, azureParameters);
        return dataExtractStatus;
    }

    private String getUrl(final String priceListId) {
        return "/api/prices/v1/dataextract/pricelist?priceListId=" + priceListId;
    }

    private String createPriceListQuery(final String priceListId) {
        return "{"
                + "'$unwind':'$priceHierarchies'}#"
                + "{'$match':{'priceHierarchies.nodeId':'" + priceListId + "'}}#"
                + "{'$unwind':'$priceHierarchies.priceByUnitOfPriceList'}#"
                + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"
                + "{'$addFields':"
                + "{"
                + "'productId': '$_id',"
                + "'priceHierarchies.priceByCurrency': {"
                + "'$arrayElemAt': ["
                + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
                + "]"
                + "}}"
                + "}#"
                + "{'$addFields':{'priceHierarchies.priceByCurrency.priceInfoList': '$priceHierarchies.priceByCurrency.mergedPriceInfoList'}}#"
                + "{'$unwind':'$priceHierarchies.priceByCurrency.priceInfoList'}#"
                + "{'$addFields':"
                + "{"
                + "'priceHierarchies.priceByCurrency.priceInfoList.validFrom':"
                + "{"
                + "'$dateToString':"
                + "{"
                + "'format': '%Y-%m-%d',"
                + "'date': '$priceHierarchies.priceByCurrency.priceInfoList.validFrom'"
                + "}}}}#"

                + "{'$addFields':"
                + "{"
                + "'priceHierarchies.priceByCurrency.priceInfoList.validTo':"
                + "{"
                + "'$dateToString':"
                + "{"
                + "'format': '%Y-%m-%d',"
                + "'date': '$priceHierarchies.priceByCurrency.priceInfoList.validTo'"
                + "}}}}#"

                + "{'$project':"
                + "{"
                + "'_id': 0,"
                + "'_class': 0,"
                + "'createdTimeStamp': 0,"
                + "'lastUpdated':0,"
                + "'priceHierarchies.lastUpdated': 0,"
                + "'priceHierarchies.priceByUnitOfPriceList': 0,"
                + "'priceHierarchies.priceByCurrency.vkp0PriceInfoList': 0,"
                + "'priceHierarchies.priceByCurrency.vka0PriceInfoList': 0,"
                + "'priceHierarchies.priceByCurrency.mergedPriceInfoList': 0,"
                + "'priceHierarchies.priceByCurrency.priceInfoList.lastUpdated': 0,"
                + "}}}";
    }

    public AciVariables createAciVariables(final String priceListId, final String statusId) {
        final AciVariables aciVariables = new AciVariables();
        aciVariables.setEnvironmentVariables(populateAciEnvironmentVariables(priceListId, statusId));
        return aciVariables;
    }

    private Map<String, String> populateAciEnvironmentVariables(final String priceListId, final String statusId) {
        final Map<String, String> aciEnvironmentVariable = new HashMap<>();
        final String currentTimestamp = getCurrentTimestampAsString();
        aciEnvironmentVariable.put("username", dbUsername);
        aciEnvironmentVariable.put("password", dbPassword);
        aciEnvironmentVariable.put("database", dbName);
        aciEnvironmentVariable.put("host", clusterUrl);
        aciEnvironmentVariable.put("collection", retailCollectionName);
        aciEnvironmentVariable.put("accountName", accountName);
        aciEnvironmentVariable.put("accountKey", accountKey);
        aciEnvironmentVariable.put("endPointSuffix", retailCollectionName);
        aciEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );
        aciEnvironmentVariable.put("containerName", containerName);
        aciEnvironmentVariable.put("storageAccessPolicyName", storageAccessPolicyName);
        aciEnvironmentVariable.put("accessExpiryInHours", accessExpiryInHours);
        aciEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
        aciEnvironmentVariable.put("defaultEndPoint", defaultEndPoint);
        aciEnvironmentVariable.put("endPointSuffix", endPointSuffix);

        aciEnvironmentVariable.put("statusId", statusId);
        aciEnvironmentVariable.put("query", createPriceListQuery(priceListId));


        return aciEnvironmentVariable;
    }

    private String getCurrentTimestampAsString() {
        final LocalDateTime localDateTime =  LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }
}

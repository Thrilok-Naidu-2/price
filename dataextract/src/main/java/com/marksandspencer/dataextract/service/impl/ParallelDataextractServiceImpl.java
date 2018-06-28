package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class ParallelDataextractServiceImpl implements ParallelDataextractService {

    private final DataExtractStatusHelper statusHelper;

    @Value("${spring.data.mongodb.retailCollectionName}")
    private String retailCollectionName;

 //   @Value("${spring.data.mongodb.username}")
    private String dbUsername = "botman";

//    @Value("${spring.data.mongodb.password}")
    private String dbPassword = "oWuMP8ps6iY3tYPp";

    @Value("${spring.data.mongodb.database}")
    private String dbName;

    @Value("${spring.data.mongodb.host}")
    private String host;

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

    Logger logger = LoggerFactory.getLogger(ParallelDataextractServiceImpl.class);

    public ParallelDataextractServiceImpl(final DataExtractStatusHelper statusHelper) {
        this.statusHelper = statusHelper;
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
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusAzure(STARTED, getUrl( priceList));
        logger.info("Starting azure client");
   //     AzureCli.main(new String[] { createQuery(priceList), retailCollectionName, dbUsername, dbPassword, host, dbName, defaultEndPoint, accountName, accountKey, endPointSuffix, blobName, containerName, storageAccessPolicyName, accessExpiryInHours});
        return dataExtractStatus;
    }

    private String getUrl(final String priceListId) {
        return "/api/prices/v1/dataextract/pricelist?priceListId=" + priceListId;
    }

    private String createQuery(final String priceListId) {
        return "'$unwind':'$priceHierarchies'},{'$match':{'priceHierarchies.nodeId':'" + priceListId + "'}}";
    }
}

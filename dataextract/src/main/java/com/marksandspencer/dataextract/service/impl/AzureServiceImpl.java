package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.AzureCli;
import com.marksandspencer.dataextract.service.AzureService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.springframework.beans.factory.annotation.Value;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class AzureServiceImpl implements AzureService {

    private final DataExtractStatusHelper statusHelper;

    @Value("${spring.data.mongodb.retailCollectionName}")
    private String retailCollectionName;

 //   @Value("${spring.data.mongodb.username}")
 //   private String dbUsername;

    public AzureServiceImpl(DataExtractStatusHelper statusHelper) {
        this.statusHelper = statusHelper;
    }

    @Override
    public DataExtractStatus callAzureCli(String salesOrg, String priceList) {

        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatus();
        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtractBySalesOrg(salesOrg, priceList);

        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }
        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtractBySalesOrg(String salesOrg, String priceList) {
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusAzure(STARTED, createUrl(salesOrg, priceList));
        AzureCli.main(new String[] { createQuery(priceList), retailCollectionName, "dbUsername", "dbPassword" });
        return dataExtractStatus;
    }

    private String createUrl(String salesOrg, String priceList){
        return "/api/prices/v1/dataextract/azure?salesOrg="+ salesOrg +"&priceList=" + priceList;
    }

    private String createQuery(String salesOrg){
        return "'$unwind':'$priceHierarchies'},{'$match':{'priceHierarchies.nodeId':'"+ salesOrg + "'}}";
    }
}

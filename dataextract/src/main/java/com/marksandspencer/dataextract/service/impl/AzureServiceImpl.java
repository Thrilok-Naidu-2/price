package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.AzureCli;
import com.marksandspencer.dataextract.service.AzureService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class AzureServiceImpl implements AzureService {

    private final DataExtractStatusHelper statusHelper;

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

        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatus(STARTED);

     //   AzureCli.main(new String[] {"123"});

        return dataExtractStatus;
    }

}

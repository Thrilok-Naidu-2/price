package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;


import com.marksandspencer.dataextract.service.AciHelper;
import com.marksandspencer.dataextract.service.AciService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class ParallelDataextractServiceImpl implements ParallelDataextractService {

    private final DataExtractStatusHelper statusHelper;

    private final AciService aciService;

    private final AzureParameters azureParameters;

    private final AciHelper aciHelper;

    Logger logger = LoggerFactory.getLogger(ParallelDataextractServiceImpl.class);

    public ParallelDataextractServiceImpl(final DataExtractStatusHelper statusHelper, final AciService aciService, final AzureParameters azureParameters , final AciHelper aciHelper) {
        this.statusHelper = statusHelper;
        this.aciService = aciService;
        this.azureParameters = azureParameters;
        this.aciHelper = aciHelper;
    }

    @Override
    public DataExtractStatus extractData(final PriceRequest priceRequest) {
        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(priceRequest.getUrl());
        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtract(priceRequest);
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                if (statusHelper.isDataExtractFailed(dataExtractStatus)) {
                    logger.error("Data extract has failed for " + priceRequest.getNodeId() + "; restarting.");
                    dataExtractStatus = restartDataExtract(priceRequest, dataExtractStatus);
                    dataExtractStatus.setExtractStatus(RESTARTED);
                } else {
                    dataExtractStatus.setExtractStatus(IN_PROGRESS);
                }
            }
        }
        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract(final PriceRequest priceRequest) {
        aciHelper.createNewAciVariableObjectWithNewTransactionId();
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, priceRequest.getUrl());
        triggerDataExtract(priceRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    private DataExtractStatus restartDataExtract(final PriceRequest priceRequest, final DataExtractStatus previousDataExtractStatus) {
        aciHelper.createNewAciVariableObjectWithNewTransactionId();
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, priceRequest.getUrl(), previousDataExtractStatus);
        triggerDataExtract(priceRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    private void triggerDataExtract(final PriceRequest priceRequest, final DataExtractStatus dataExtractStatus) {
        logger.info("Starting azure client");
        final AciVariables aciVariables = aciHelper.populateAciVariables(priceRequest, dataExtractStatus.getId());
        aciService.startAciContainer(aciVariables, azureParameters);
    }

}

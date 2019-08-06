package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.AciHelper;
import com.marksandspencer.dataextract.service.AciService;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class ParallelDataextractServiceImpl implements ParallelDataextractService {

    private final DataExtractStatusHelper statusHelper;

    private final AciService aciService;

    private final AzureParameters azureParameters;

    private final AciHelper aciHelper;

    private final KubernetesPodService kubernetesPodService;

    private final DataExtractHelper dataExtractHelper;

    private final KubernetesParameters kubernetesParameters;

    @Value("${price.uuid.key:x-transaction-id}")
    private String appUuidKey;

    public void setAppUuidKey(String appUuidKey) {
        this.appUuidKey = appUuidKey;
    }

    Logger logger = LoggerFactory.getLogger(ParallelDataextractServiceImpl.class);

    // will need to remove AciHelper,AciService,AzureParameters once kubepod is smoothly working
    public ParallelDataextractServiceImpl(final DataExtractStatusHelper statusHelper, final AciService aciService, final AzureParameters azureParameters ,
                                          final AciHelper aciHelper, final KubernetesPodService kubernetesPodService, final DataExtractHelper dataExtractHelper, final KubernetesParameters kubernetesParameters) {
        this.statusHelper = statusHelper;
        this.aciService = aciService;
        this.azureParameters = azureParameters;
        this.aciHelper = aciHelper;
        this.kubernetesPodService = kubernetesPodService;
        this.dataExtractHelper = dataExtractHelper;
        this.kubernetesParameters = kubernetesParameters;
    }

    @Override
    public DataExtractStatus extractData(final PriceRequest priceRequest) {
        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(priceRequest.getUrl());
        if (statusHelper.needNewExtract(dataExtractStatus, priceRequest.getExtractName())) {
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
        final String transactionId = CommonUtils.generateTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, priceRequest.getUrl(), transactionId, priceRequest.getNodeId());
        triggerDataExtract(priceRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    private DataExtractStatus restartDataExtract(final PriceRequest priceRequest, final DataExtractStatus previousDataExtractStatus) {
        final String transactionId = CommonUtils.generateTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, priceRequest.getUrl(), previousDataExtractStatus, transactionId);
        triggerDataExtract(priceRequest, dataExtractStatus);
        return dataExtractStatus;
    }



    private void triggerDataExtract(final PriceRequest priceRequest, final DataExtractStatus dataExtractStatus) {
        logger.info("Starting azure client");
        /*final AciVariables aciVariables = aciHelper.populateAciVariables(priceRequest, dataExtractStatus.getId(), dataExtractStatus.getTransactionId());
        aciService.startAciContainer(aciVariables, azureParameters);*/
        DataExtractVariables dataExtractVariables = dataExtractHelper.populateDataExtractVariables(priceRequest, dataExtractStatus.getId(), dataExtractStatus.getTransactionId());
        kubernetesPodService.createKubernetesPod(dataExtractVariables, kubernetesParameters);

        CompletableFuture.runAsync(() -> {
            getStatusKubernetesPod(dataExtractStatus);
        });
    }


    @Async
    public void getStatusKubernetesPod(final DataExtractStatus dataExtractStatus) {
        try {
            Thread.sleep(200000);
        } catch (InterruptedException exception) {
            logger.error("Exception while waiting for " + exception.getMessage(), exception);
        }
        logger.info("DataExtract Failed : {}", statusHelper.isDataExtractFailed(dataExtractStatus));
        if (statusHelper.isDataExtractFailed(dataExtractStatus)) {
            logger.error("DataExtract pod is failing");
        }
    }

}

package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.RESTARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class ParallelDataextractServiceImpl implements ParallelDataextractService {

    private final DataExtractStatusHelper statusHelper;

    private final KubernetesPodService kubernetesPodService;

    private final DataExtractHelper dataExtractHelper;

    private final KubernetesParameters kubernetesParameters;

    private final Executor executor;

    @Value("${price.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Value("${price.dataExtractStatusCheckInterval}")
    private int dataExtractStatusCheckInterval;

    public void setDataExtractStatusCheckInterval(int dataExtractStatusCheckInterval) {
        this.dataExtractStatusCheckInterval = dataExtractStatusCheckInterval;
    }

    public void setAppUuidKey(String appUuidKey) {
        this.appUuidKey = appUuidKey;
    }

    Logger logger = LoggerFactory.getLogger(ParallelDataextractServiceImpl.class);

    public ParallelDataextractServiceImpl(final DataExtractStatusHelper statusHelper, final KubernetesPodService kubernetesPodService, final DataExtractHelper dataExtractHelper, final KubernetesParameters kubernetesParameters, final Executor executor) {
        this.statusHelper = statusHelper;
        this.kubernetesPodService = kubernetesPodService;
        this.dataExtractHelper = dataExtractHelper;
        this.kubernetesParameters = kubernetesParameters;
        this.executor = executor;
    }

    @Override
    public DataExtractStatus extractData(final PriceRequest priceRequest) {
        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(priceRequest.getUrl());
        if (statusHelper.needNewExtract(dataExtractStatus, priceRequest.getExtractName())) {
            dataExtractStatus = startDataExtract(priceRequest);
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                if (statusHelper.isDataExtractFailed(dataExtractStatus)) {
                    logger.info(" ExtractTime and Heartbeat time are stale or null");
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


    public void triggerDataExtract(final PriceRequest priceRequest, final DataExtractStatus dataExtractStatus) {
        logger.info("Starting azure client");
        DataExtractVariables dataExtractVariables = dataExtractHelper.populateDataExtractVariables(priceRequest, dataExtractStatus.getId(), dataExtractStatus.getTransactionId());
        KubernetesParameters customisedKubeParameters = getCustomisedKubeParameter(priceRequest);
        kubernetesPodService.createKubernetesPod(dataExtractVariables, customisedKubeParameters);
        executor.execute(() -> {
            try {
                logger.info("BeforeSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
                TimeUnit.SECONDS.sleep(dataExtractStatusCheckInterval);
                logger.info("AfterSleep DataExtractStatusURI " + dataExtractStatus.getExtractUrl() + ", time " + Instant.now());
            } catch (InterruptedException exception) {
                logger.error("Exception while waiting for " + exception.getMessage(), exception);
                Thread.currentThread().interrupt();
            }
            DataExtractStatus newDataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(dataExtractStatus.getExtractUrl());
            if (statusHelper.isDataExtractionRunningOrRestarted(newDataExtractStatus) && statusHelper.isDataExtractFailed(newDataExtractStatus)) {
                statusHelper.logErrorMessage("DataExtract pod is not responding", dataExtractStatus);
            } else {
                logger.info("DataExtract pods is Running");
            }
        });
    }

    private KubernetesParameters getCustomisedKubeParameter(PriceRequest priceRequest) {
        return new KubernetesParameters(this.kubernetesParameters.getConfigFileName(),
                this.kubernetesParameters.getPodName() + "-n" + StringUtils.toRootLowerCase(priceRequest.getNodeId()),
                this.kubernetesParameters.getNamespace(),
                this.kubernetesParameters.getService(),
                this.kubernetesParameters.getImage(),
                this.kubernetesParameters.getConfigFileLocation(),
                this.kubernetesParameters.getResourceRequest(),
                this.kubernetesParameters.getResourceLimit(),
                this.kubernetesParameters.getV1PodSecurityContext());
    }

}

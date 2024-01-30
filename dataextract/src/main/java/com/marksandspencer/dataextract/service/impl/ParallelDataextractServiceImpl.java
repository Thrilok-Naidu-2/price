package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractDynamicPodMonitor;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ParallelDataextractService;
import com.marksandspencer.utils.logging.LoggingUtils;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;

import java.util.Arrays;
import java.util.concurrent.Executor;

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

    String Extract_url = "extractUrl";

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
                    MDC.put(Extract_url, priceRequest.getUrl());
                    logger.info(" ExtractTime and Heartbeat time are stale or null");
                    logger.error("Data extract has failed for {} ; restarting", priceRequest.getNodeId());
                    MDC.remove(Extract_url);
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
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, priceRequest.getUrl(), transactionId, priceRequest.getNodeId());
        triggerDataExtract(priceRequest, dataExtractStatus);
        return dataExtractStatus;
    }

    private DataExtractStatus restartDataExtract(final PriceRequest priceRequest, final DataExtractStatus previousDataExtractStatus) {
        final String transactionId = LoggingUtils.retrieveTransactionId(appUuidKey);
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatusByUrl(STARTED, priceRequest.getUrl(), previousDataExtractStatus, transactionId);
        triggerDataExtract(priceRequest, dataExtractStatus);
        return dataExtractStatus;
    }


    public void triggerDataExtract(final PriceRequest priceRequest, final DataExtractStatus dataExtractStatus) {
        DynamicPodAppProperties dataExtractVariables = dataExtractHelper.populateDataExtractVariables(priceRequest, dataExtractStatus.getId(), this.appUuidKey, dataExtractStatus.getTransactionId());
        KubernetesParameters customisedKubeParameters = getCustomisedKubeParameter(priceRequest);
        kubernetesPodService.createKubernetesPod(dataExtractVariables, customisedKubeParameters, Arrays.asList(this.appUuidKey, Extract_url), this.appUuidKey);
        var dataExtractDynamicPodMonitor = new DataExtractDynamicPodMonitor(
                statusHelper, dataExtractStatus, dataExtractStatusCheckInterval, appUuidKey, MDC.get(appUuidKey));
        executor.execute(dataExtractDynamicPodMonitor);
    }

    private KubernetesParameters getCustomisedKubeParameter(PriceRequest priceRequest) {
        StringBuilder podNameBuilder = new StringBuilder();
        podNameBuilder.append(this.kubernetesParameters.getPodName());
        podNameBuilder.append(priceRequest.getNodeId().isEmpty() ?
                "" : "-n" + StringUtils.toRootLowerCase(priceRequest.getNodeId()));
        podNameBuilder.append(priceRequest.getUrl().contains("delta") ? "-delta" : "-full");
        podNameBuilder.append(priceRequest.isStorePrice() ? "-wsp" : "-wosp");
        return new KubernetesParameters(this.kubernetesParameters.getConfigFileName(),
                podNameBuilder.toString(),
                this.kubernetesParameters.getNamespace(),
                this.kubernetesParameters.getService(),
                this.kubernetesParameters.getImage(),
                this.kubernetesParameters.getImagePullSecrets(),
                this.kubernetesParameters.getConfigFileLocation(),
                this.kubernetesParameters.getResourceRequest(),
                this.kubernetesParameters.getResourceLimit(),
                this.kubernetesParameters.getSecurityContext(),
                this.kubernetesParameters.getNodeSelector(),
                this.kubernetesParameters.getTolerations());
    }

}

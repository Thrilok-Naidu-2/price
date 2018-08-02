package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.FailedResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.HttpStatus;
import java.time.Instant;


public class ResponseBuilder {

    @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}")
    public String storageAccessPolicyName;

    @Value("${storage.blob.resourceContext.parallelExtract.containerName}")
    public  String containerName;

    @Autowired
    public ParallelExtractProcessingConfig processingConfig;

    @Autowired
    public CloudBlobService cloudBlobService;

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final BlobManager blobManagerJson;

    private final BlobManager blobManagerZipped;

    private static final String ONGOING_STATUS = "ONGOING";

    private static final String COMPLETED_STATUS = "COMPLETED";

    private static final String FAILED_STATUS = "FAILED";

    public static final String PARALLEL_PRICE = "parallelPriceList";

    public ResponseBuilder(final DataExtractTimeUtils dataExtractTimeUtils,
                           final BlobManager blobManagerJson,
                           final BlobManager blobManagerZipped) {
        this.dataExtractTimeUtils = dataExtractTimeUtils;
        this.blobManagerJson = blobManagerJson;
        this.blobManagerZipped = blobManagerZipped;
    }

    public DataExtractResponse createResponse(final DataExtractStatus dataExtractStatus) {

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED: {
                return createStartedResponse(dataExtractStatus);
            }
            case IN_PROGRESS: {
                return createInProgressResponse(dataExtractStatus);
            }

            case COMPLETED: {
                return createCompletedResponse(dataExtractStatus);
            }

            case FAILED: {
                return createFailedResponse(dataExtractStatus);
            }

            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }

    }

    public HttpStatus selectStatusCode(final DataExtractStatus dataExtractStatus) {

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED: {
                return HttpStatus.ACCEPTED;
            }
            case IN_PROGRESS: {
                return HttpStatus.ACCEPTED;
            }

            case COMPLETED: {
                return HttpStatus.CREATED;
            }

            case FAILED: {
                return HttpStatus.ACCEPTED;
            }

            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }

    }

    private OngoingResponse createStartedResponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingResponse(dataExtractStatus, ExtractStatus.STARTED);
    }

    private OngoingResponse createInProgressResponse(final DataExtractStatus dataExtractStatus) {

        return createOngoingResponse(dataExtractStatus, ExtractStatus.IN_PROGRESS);
    }

    private OngoingResponse createOngoingResponse(final DataExtractStatus dataExtractStatus, final ExtractStatus extractStatus) {
        OngoingResponse response = null;
        final Instant startedAt = dataExtractStatus.getExtractTime();
        final Instant expectedAt = dataExtractTimeUtils.getExpectedTime(startedAt);
        final Instant heartbeat = dataExtractStatus.getHeartbeat();
        if (StringUtils.equals(dataExtractStatus.getExtractName() , PARALLEL_PRICE)) {
            response = (OngoingResponse) getParallelPriceResponse( dataExtractStatus , extractStatus , ONGOING_STATUS , startedAt , heartbeat , expectedAt, null);
        } else {
            response = new OngoingResponse(extractStatus, getSasUrl(), getZippedSasUrl(), startedAt, expectedAt);
        }

        return response;
    }

    private CompletedResponse createCompletedResponse(final DataExtractStatus dataExtractStatus) {
        CompletedResponse response = null;
        final Instant createdAt = dataExtractStatus.getExtractTime();
        final Instant expiresAt = dataExtractTimeUtils.getExpiryTime(createdAt);
        final Instant heartbeat = dataExtractStatus.getHeartbeat();
        if (StringUtils.equals(dataExtractStatus.getExtractName() , PARALLEL_PRICE)) {
            response = (CompletedResponse) getParallelPriceResponse( dataExtractStatus , null , COMPLETED_STATUS , createdAt , heartbeat , null, expiresAt);
        } else {
            response = new CompletedResponse(ExtractStatus.COMPLETED, getSasUrl(), getZippedSasUrl(), createdAt, expiresAt);
        }
        return response;
    }

    private FailedResponse createFailedResponse(final DataExtractStatus dataExtractStatus) {
        FailedResponse response = null;
        final Instant startedAt = dataExtractStatus.getExtractTime();
        final Instant heartbeat = dataExtractStatus.getHeartbeat();
        if (StringUtils.equals(dataExtractStatus.getExtractName() , PARALLEL_PRICE)) {
            response = (FailedResponse) getParallelPriceResponse( dataExtractStatus , ExtractStatus.FAILED , "FAILED" , startedAt , heartbeat , null, null);
        } else {
            response = new FailedResponse(ExtractStatus.FAILED, getSasUrl(), getZippedSasUrl(), startedAt, heartbeat);
        }

        return response;
    }

    private DataExtractResponse getParallelPriceResponse(final DataExtractStatus dataExtractStatus , final ExtractStatus extractStatus , final String responseType , final Instant startedAt , final Instant heartbeat, final Instant expectedAt , final Instant expiresAt) {
        final BlobManager blobManager = getBlobManager(getDataextractBlobContext(dataExtractStatus));
        final BlobManager zippedBlobManager = getBlobManager(getZippedDataextractBlobContext(dataExtractStatus));
        DataExtractResponse response = null;
        if (StringUtils.equals(responseType , ONGOING_STATUS)) {
            response = new OngoingResponse(extractStatus, getSharedAccessUrl(blobManager) , getSharedAccessUrl(zippedBlobManager), startedAt, expectedAt);
        } else if (StringUtils.equals(responseType , COMPLETED_STATUS)) {
            response = new CompletedResponse(ExtractStatus.COMPLETED, getSharedAccessUrl(blobManager), getSharedAccessUrl(zippedBlobManager), startedAt, expiresAt);
        } else if (StringUtils.equals(responseType, FAILED_STATUS)) {
            response = new FailedResponse(extractStatus, getSharedAccessUrl(blobManager), getSharedAccessUrl(zippedBlobManager), startedAt, heartbeat);
        }
        return response;

    }

    public ErrorResponse createErrorResponse(final Throwable throwable) {
        return createErrorResponse(throwable.getMessage());
    }

    public ErrorResponse createErrorResponse(String message) {
        return new ErrorResponse(message);
    }

    private String getSasUrl() {
        return blobManagerJson.getSharedAccessSignatureUriWithPolicy();
    }

    private String getZippedSasUrl() {
        return blobManagerZipped.getSharedAccessSignatureUriWithPolicy();
    }

    private String getSharedAccessUrl(final BlobManager blobManager) {
        return blobManager.getSharedAccessSignatureUriWithPolicy();
    }

    private DataExtractBlobContext getDataextractBlobContext(final DataExtractStatus dataExtractStatus) {
        return new DataExtractBlobContext(dataExtractStatus.getBlobName() , storageAccessPolicyName, containerName, processingConfig);
    }

    public DataExtractBlobContext getZippedDataextractBlobContext(final DataExtractStatus dataExtractStatus) {
        return new DataExtractBlobContext(dataExtractStatus.getZippedBlobName() , storageAccessPolicyName, containerName, processingConfig);
    }

    private BlobManager getBlobManager(final DataExtractBlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }


}


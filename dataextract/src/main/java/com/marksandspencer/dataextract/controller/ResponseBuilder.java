package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.http.HttpStatus;

import java.time.Instant;

public class ResponseBuilder {

    private final DataExtractTimeUtils dataExtractTimeUtils;

    private final BlobManager blobManagerJson;

    private final BlobManager blobManagerZipped;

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
                throw new NotImplementedException("There is no use case where we return response with FAILED status.");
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
                throw new NotImplementedException("There is no use case where we return response with FAILED status.");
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
        final Instant startedAt = dataExtractStatus.getExtractTime();

        final Instant expectedAt = dataExtractTimeUtils.getExpectedTime(startedAt);

        final OngoingResponse response = new OngoingResponse(extractStatus, getSasUrl(), getZippedSasUrl(), startedAt, expectedAt);

        return response;
    }

    private CompletedResponse createCompletedResponse(final DataExtractStatus dataExtractStatus) {

        final Instant createdAt = dataExtractStatus.getExtractTime();

        final Instant expiresAt = dataExtractTimeUtils.getExpiryTime(createdAt);

        final CompletedResponse response = new CompletedResponse(ExtractStatus.COMPLETED, getSasUrl(), getZippedSasUrl(), createdAt, expiresAt);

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
}

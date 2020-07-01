package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.response.CompletedResponse;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.domain.response.ErrorResponse;
import com.marksandspencer.dataextract.domain.response.OngoingResponse;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import org.apache.commons.lang3.NotImplementedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.Instant;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Response Builder Test")
public class ResponseBuilderTest {

    private static final String EXTRACT_NAME = "anyExtractName";

    private static final String EXTRACT_URL = "/api/prices/v1/dataextract/price";

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final Instant CREATED_AT = Instant.parse("2017-06-19T12:20:30.456Z");

    private static final Instant EXPIRES_AT = Instant.parse("2017-06-19T13:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String SAS_TEST_ZIPPED_URL = "https://sastestzippedurl";

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String ERROR_MESSAGE = "error message";

    private static final String TRANSACTION_ID = "1a32f58930o";

    private static final String NAME_DUMMY = "";

    @Mock
    DataExtractStatus dataExtractStatus;

    @Mock(name = "retailPriceBlobManagerJson")
    private BlobManager jsonBlobManager;

    @Mock(name = "retailPriceBlobManagerZipped")
    private BlobManager zipBlobManager;

    @Mock
    private DataExtractTimeUtils dataExtractTimeUtils;

    @Mock
    private ParallelDataExtractUtils parallelDataExtractUtils;

    private ResponseBuilder responseBuilder;

    // Had to set constructor here so the correct blobmanagers are initialised
    @BeforeEach
    public void setup() {
        responseBuilder = new ResponseBuilder(dataExtractTimeUtils, parallelDataExtractUtils, jsonBlobManager, zipBlobManager);
    }

    @Test
    @DisplayName("Create Started Response")
    public void createStartedResponse() {
        testOngoingResponseCreation(STARTED);
    }

    @Test
    @DisplayName("Create In Progress Response")
    public void createInProgressResponse() {
        testOngoingResponseCreation(IN_PROGRESS);
    }

    private void testOngoingResponseCreation(ExtractStatus extractStatus) {
        DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, extractStatus, EXTRACT_URL, CURRENT_TIME, TRANSACTION_ID);
        when(dataExtractTimeUtils.getExpectedTime(CURRENT_TIME)).thenReturn(EXPECTED_AT);
        when(jsonBlobManager.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);
        when(zipBlobManager.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_ZIPPED_URL);
        DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus, NAME_DUMMY);
        OngoingResponse expectedResponse = new OngoingResponse(extractStatus, SAS_TEST_URL, SAS_TEST_ZIPPED_URL, CURRENT_TIME, EXPECTED_AT, TRANSACTION_ID);
        assertEquals(expectedResponse, result);
    }

    @Test
    @DisplayName("Create Completed Response")
    public void createCompletedResponse() {
        DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CREATED_AT, COMPLETED, EXTRACT_URL, CURRENT_TIME, TRANSACTION_ID);
        when(dataExtractTimeUtils.getExpiryTime(dataExtractStatus, NAME_DUMMY)).thenReturn(EXPIRES_AT);
        when(jsonBlobManager.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);
        when(zipBlobManager.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_ZIPPED_URL);
        DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus, NAME_DUMMY);
        CompletedResponse expectedResponse = new CompletedResponse(COMPLETED, SAS_TEST_URL, SAS_TEST_ZIPPED_URL, CREATED_AT, EXPIRES_AT, TRANSACTION_ID);
        assertEquals(expectedResponse, result);
    }

    @Test
    @Disabled("Response Builder Tests to be updated as part of a larger refactor.")
    @DisplayName("Create Response Not Implemented For Failed Status")
    public void createResponseNotImplementedForFailedStatus() {
        assertThrows(NotImplementedException.class, () -> {
            DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, CURRENT_TIME, FAILED, EXTRACT_URL, CURRENT_TIME, TRANSACTION_ID);
            DataExtractResponse result = responseBuilder.createResponse(dataExtractStatus, NAME_DUMMY);
        });
    }

    @Test
    @DisplayName("Create Error Response With Message")
    public void createErrorResponseWithMessage() {
        ErrorResponse completedResponse = responseBuilder.createErrorResponse(ERROR_MESSAGE);
        ErrorResponse expectedResponse = new ErrorResponse(ERROR_MESSAGE);
        assertEquals(expectedResponse, completedResponse);
    }

    @Test
    @DisplayName("Create Error Response From Exception")
    public void createErrorResponseFromException() {
        Throwable throwable = new IllegalArgumentException(TEST_EXCEPTION_MESSAGE);
        ErrorResponse completedResponse = responseBuilder.createErrorResponse(throwable);
        ErrorResponse expectedResponse = new ErrorResponse(TEST_EXCEPTION_MESSAGE);
        assertEquals(expectedResponse, completedResponse);
    }

    @Test
    @DisplayName("Select Status Code For Started")
    public void selectStatusCodeForStarted() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(STARTED);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        assertEquals(HTTP_CODE_ACCEPTED, statusCode.value());
    }

    @Test
    @DisplayName("Select Status Code For In Progress")
    public void selectStatusCodeForInProgress() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(IN_PROGRESS);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        assertEquals(HTTP_CODE_ACCEPTED, statusCode.value());
    }

    @Test
    @DisplayName("Select Status Code For Completed")
    public void selectStatusCodeForCompleted() {
        when(dataExtractStatus.getExtractStatus()).thenReturn(COMPLETED);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);
        assertEquals(HTTP_CODE_CREATED, statusCode.value());
    }

    @Test
    @Disabled("Response Builder Tests to be updated as part of a larger refactor.")
    @DisplayName("Select Status Code Not Implemented For Failed Status")
    public void selectStatusCodeNotImplementedForFailedStatus() {
        assertThrows(NotImplementedException.class, () -> {
            when(dataExtractStatus.getExtractStatus()).thenReturn(FAILED);
            responseBuilder.selectStatusCode(dataExtractStatus);
        });
    }
}

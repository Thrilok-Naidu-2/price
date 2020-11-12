package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@Component
public class ParallelPriceIntegrationTestHelper {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_OK = 200;

    private static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-ongoing-response.schema.json";

    private static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    private static final String STATUS_FIELD = "status";

    private static final String blobName = "price.json";

    private static final String zippedBlobName = "price.json.gz";

    private static final  String EXTRACT_NAME = "parallelPriceList";

    private static final String RESOURCE_URL_FIELD = "resourceUrl";

    private static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";

    protected static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-price.schema.json";

    protected static final String EXTRACT_PRICELISTBYSTARTDATE_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-pricelistbystartdate.schema.json";

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    ParallelExtractProcessingConfig processingConfig;

    @Autowired
    private UserConfig userConfig;

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    protected void givenFirstExtract(String extractName) {
        ensureStatusEmpty(extractName);
    }

    protected void ensureStatusEmpty(String extractName) {
        dataExtractStatusRepository.deleteAll();
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(extractName);
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.deleteById(dataExtractStatus.getId());
        }
    }

    protected void sendExtractRequestAndAssertStartedResponse(String requestUrl) {
        final ValidatableResponse body =
                when()
                        .get(requestUrl)
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()));
    }

    protected void sendExtractRequestAndAssertInProgressResponse(String requestUrl) {
        final ValidatableResponse body =
                given().urlEncodingEnabled(false)
                .when()
                        .get(requestUrl)
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(IN_PROGRESS.name()));
    }

    protected ValidatableResponse sendExtractRequestAndAssertCompletedResponse(String requestUrl) {
        final ValidatableResponse completedMessage =
                when()
                        .get(requestUrl)
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()));
        return completedMessage;
    }

    protected ValidatableResponse sendPriceListByStartDateRequestAssertCompletedResponse(String requestUrl) {
        final ValidatableResponse completedMessage =
                when()
                        .get(requestUrl)
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(STATUS_FIELD, is(COMPLETED.name()));
        return completedMessage;
    }

    protected void waitForCompletion(String extractName) {
        final Instant start = getCurrentTime();
        final int waitingTimeInsSec =  processingConfig.getEstimatedTimeToCreateInSec() * 3;
        final Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            try {
                Thread.sleep( 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }

            DataExtractStatus dataExtractStatus = dataExtractStatusRepository.findByExtractNameAndExtractStatus(extractName, ExtractStatus.COMPLETED);

            if (null !=  dataExtractStatus && dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (null !=  dataExtractStatus && dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    protected void givenExtractExpired(String extractName, String requestUrl, String transactionId) {
        ensureStatusEmpty(extractName);
        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(extractName, getTimeOutsideInterval(), COMPLETED, requestUrl, Instant.now(), transactionId);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected void givenExtractStarted(String extractName, String requestUrl, String transactionId) {
        ensureStatusEmpty(extractName);
        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(extractName, getCurrentTime(), STARTED, requestUrl, Instant.now(), transactionId);
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected String getSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    protected String getZippedSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(ZIPPED_RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    protected void startExtraction(String requestUrl) {
        sendExtractRequestAndAssertStartedResponse(requestUrl);
    }

    public ValidatableResponse getBlobContentForCompletedMessage(String extractName, String requestUrl) throws UnsupportedEncodingException {
        givenFirstExtract(extractName);
        startExtraction(requestUrl);
        waitForCompletion(extractName);
        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse(requestUrl);
        final String sasUri = getSasUri(completedMessage);
        final ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK).body(JsonSchemaValidator.matchesJsonSchemaInClasspath(ParallelPriceIntegrationTestHelper.EXTRACT_CONTENT_SCHEMA_JSON));
        return blobContent;
    }

    public ValidatableResponse getBlobContentForCompletedPriceListByStartDateMessage(String extractName, String requestUrl) throws UnsupportedEncodingException {
        givenFirstExtract(extractName);
        startExtraction(requestUrl);
        waitForCompletion(extractName);
        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse(requestUrl);
        final String sasUri = getSasUri(completedMessage);
        final ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK).body(JsonSchemaValidator.matchesJsonSchemaInClasspath(ParallelPriceIntegrationTestHelper.EXTRACT_PRICELISTBYSTARTDATE_CONTENT_SCHEMA_JSON));;
        return blobContent;
    }

    protected String extractUnZipValidateAndReturnContent(Response response) throws IOException {
        byte[] contentAsByte = response.asByteArray();

        String content = "";
        try (
                GZIPInputStream gzis = new GZIPInputStream(new ByteArrayInputStream(contentAsByte));
                InputStreamReader reader = new InputStreamReader(gzis);
                BufferedReader in = new BufferedReader(reader)
        ) {

            String read;
            while ((read = in.readLine()) != null) {
                content = content + read;
            }
        }

        JsonSchemaValidator jsonSchemaValidator = JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON);

        assertTrue(jsonSchemaValidator.matches(content), "Expected schema to validate json");

        return content;
    }

    protected String extractUnZipPriceListByStartDateAndReturnContent(Response response) throws IOException {
        byte[] contentAsByte = response.asByteArray();

        String content = "";
        try (
                GZIPInputStream gzis = new GZIPInputStream(new ByteArrayInputStream(contentAsByte));
                InputStreamReader reader = new InputStreamReader(gzis);
                BufferedReader in = new BufferedReader(reader)
        ) {

            String read;
            while ((read = in.readLine()) != null) {
                content = content + read;
            }
        }

        JsonSchemaValidator jsonSchemaValidator = JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_PRICELISTBYSTARTDATE_CONTENT_SCHEMA_JSON);

        assertTrue(jsonSchemaValidator.matches(content), "Expected schema to validate json");

        return content;
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(processingConfig.getExtractInterval() + 3, HOURS);
    }

    protected String getExtractName() {
        return EXTRACT_NAME;
    }


}

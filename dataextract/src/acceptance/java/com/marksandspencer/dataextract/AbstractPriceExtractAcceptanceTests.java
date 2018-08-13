package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.PriceConfig;
import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("acceptancetest")
public abstract class AbstractPriceExtractAcceptanceTests {

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    protected static final int HTTP_CODE_ACCEPTED = 202;

    protected static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    protected static final String STATUS_FIELD = "status";

    protected static final String RESOURCE_URL_FIELD = "resourceUrl";

    protected static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";

    protected static final String STARTED_TIME_FIELD = "started";

    protected static final String EXPECTED_TIME_FIELD = "expected";

    protected static final String CREATED_TIME_FIELD = "created";

    protected static final String EXPIRY_TIME_FIELD = "expires";

    protected static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-price.schema.json";

    protected static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-ongoing-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    private static final String EXTRACT_URL = "/api/prices/v1/dataextract/price";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    @LocalServerPort
    protected int port;

    @Autowired
    protected PriceConfig priceConfig;

    @Autowired
    protected DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    protected UserConfig userConfig;

    protected abstract String getExtractName();

    protected abstract String getRequestPath();

    protected abstract DataExtractBlobContext getBlobContextJson();

    protected abstract DataExtractBlobContext getZippedBlobContext();

    protected abstract ProcessingConfig getProcessingConfig();

    protected abstract void assertEmptyCollection();

    protected abstract void buildTestFixture();

    protected abstract void clearUpTestFixure();

    protected abstract void assertContentValues(ValidatableResponse blobContent);

    protected abstract void assertContentValues(final String blobContent) throws IOException;

    @Before
    public void setup() {
        setAuthentication();
        assertEmptyCollection();
        buildTestFixture();
    }

    @After
    public void teardown() {
        clearUpTestFixure();
    }

    @Test
    public void shouldStartExtractionWhenFirstExtract() {
        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();

        //Not to effect the subsequent tests
        waitForCompletion();
    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();

        sendExtractRequestAndAssertStartedResponse();

        //Not to effect the subsequent tests
        waitForCompletion();
    }

    private void sendExtractRequestAndAssertStartedResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(ZIPPED_RESOURCE_URL_FIELD, startsWith(getZippedResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
    }

    private void sendExtractRequestAndAssertInProgressResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(ZIPPED_RESOURCE_URL_FIELD, startsWith(getZippedResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON));

        assertContentValues(blobContent);
    }

    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        final String zippedSasUri = getZippedSasUri(completedMessage);

        Response blobContentZipped =
                when()
                        .get(zippedSasUri)
                .then()
                        .statusCode(HTTP_CODE_OK)
                        .extract()
                        .response();

        // unzip
        String blobContent = extractUnZipValidateAndReturnContent(blobContentZipped);

        assertContentValues(blobContent);
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()))
                        .body(ZIPPED_RESOURCE_URL_FIELD, startsWith(getZippedResourceUrlHead()));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }


    private String extractUnZipValidateAndReturnContent(Response response) throws IOException {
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

        assertTrue("Expected schema to validate json", jsonSchemaValidator.matches(content));

        return content;
    }

    private String getPath() {
        return priceConfig.getEndpoint() + ":" + port + getRequestPath();
    }

    private String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private String getZippedSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(ZIPPED_RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private void givenFirstExtract() {
        ensureStatusEmpty();
    }

    private void givenExtractExpired() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED, getRequestPath(), Instant.now());
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED, getRequestPath(), Instant.now());
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected void ensureStatusEmpty() {
        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(getProcessingConfig().getExtractInterval() + 3, HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void waitForCompletion() {
        Instant start = getCurrentTime();
        int waitingTimeInsSec =  getProcessingConfig().getEstimatedTimeToCreateInSec() * 3;
        Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            try {
                Thread.sleep( 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }

            DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    private void assertStartAndExpectedTime(ValidatableResponse body) {
        String started = body.extract().path(STARTED_TIME_FIELD);
        String expected = body.extract().path(EXPECTED_TIME_FIELD);

        Instant startedAt = Instant.parse(started);
        Instant expectedAt = Instant.parse(expected);

        assertEquals(getProcessingConfig().getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(getProcessingConfig().getExtractInterval(), ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

    private String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + getBlobContextJson().getContainerName() + "/" + getBlobContextJson().getBlobName();
    }

    private String getZippedResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + getZippedBlobContext().getContainerName() + "/" + getZippedBlobContext().getBlobName();
    }
}

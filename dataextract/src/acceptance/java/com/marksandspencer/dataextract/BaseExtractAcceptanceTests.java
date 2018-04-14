package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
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
import java.net.URI;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.zip.GZIPInputStream;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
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
@ActiveProfiles("test")
@TestPropertySource(properties = {"security.basic.enabled = false"})
public abstract class BaseExtractAcceptanceTests {

    protected static final int HTTP_CODE_OK = 200;

    protected static final int HTTP_CODE_CREATED = 201;

    protected static final int HTTP_CODE_ACCEPTED = 202;

    protected static final String STATUS_FIELD = "status";

    protected static final String RESOURCE_URL_FIELD = "resourceUrl";

    protected static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";

    protected static final String STARTED_TIME_FIELD = "started";

    protected static final String EXPECTED_TIME_FIELD = "expected";

    protected static final String CREATED_TIME_FIELD = "created";

    protected static final String EXPIRY_TIME_FIELD = "expires";

    protected static final String ONGOING_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-ongoing-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    protected static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-price.schema.json";

    @LocalServerPort
    protected int port;

    @Autowired
    protected DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    protected UserConfig userConfig;

    protected abstract String getExtractName();

    protected abstract String getExtractPath();

    protected abstract URI getBaseUrl();

    protected abstract String getResourceUrlHead();

    protected abstract String getZippedResourceUrlHead();

    protected abstract String getExtractContentSchemaJson();

    protected abstract int getExtractInterval();

    protected abstract int getEstimatedTimeToCreateInSec();

    protected abstract void assertContentValues(ValidatableResponse blobContent);

    protected abstract void assertContentValues(String blobContent) throws IOException;

    protected abstract void createTestEntities();

    protected abstract void deleteTestEntities();

    @Before
    public void setup() {
        setAuthentication();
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

    protected void sendExtractRequestAndAssertStartedResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(ONGOING_RESPONSE_SCHEMA_JSON))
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

    protected void sendExtractRequestAndAssertInProgressResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(ONGOING_RESPONSE_SCHEMA_JSON))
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

        final String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getExtractContentSchemaJson()));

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

    protected ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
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

    protected void buildTestFixture() {
        createTestEntities();
        ensureStatusEmpty();
    }

    protected void clearUpTestFixure() {
        deleteTestEntities();
        ensureStatusEmpty();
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

    protected String getPath() {
        return getBaseUrl() + ":" + port + getExtractPath();
    }

    protected String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");

        return decodedSasUri;
    }

    protected String getZippedSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(ZIPPED_RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    protected void givenFirstExtract() {
        ensureStatusEmpty();
    }

    protected void givenExtractExpired() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected void givenExtractStarted() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected void ensureStatusEmpty() {
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    protected Instant getTimeOutsideInterval() {
        return Instant.now().minus(getExtractInterval() + 1, HOURS);
    }

    protected Instant getCurrentTime() {
        return Instant.now();
    }

    protected void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    protected void waitForCompletion() {
        //TODO: timing is set to an experimental value, would be good to improve it as par tof MFS-437

        int estimatedTimeToCreateInSec = getEstimatedTimeToCreateInSec();
        Instant start = getCurrentTime();
        int waitingTimeInsSec = estimatedTimeToCreateInSec * 3;
        Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            try {
                Thread.sleep(estimatedTimeToCreateInSec * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }

            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    protected void assertStartAndExpectedTime(ValidatableResponse body) {
        String started = body.extract().path(STARTED_TIME_FIELD);
        String expected = body.extract().path(EXPECTED_TIME_FIELD);

        Instant startedAt = Instant.parse(started);
        Instant expectedAt = Instant.parse(expected);

        assertEquals(getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    protected void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(getExtractInterval(), ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }
}

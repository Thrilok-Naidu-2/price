package com.marksandspencer.dataextract;


import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import com.marksandspencer.dataextract.configuration.PriceConfig;
import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.After;
import org.junit.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.*;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


import static com.marksandspencer.dataextract.domain.status.ExtractStatus.*;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        { "security.basic.enabled = false"})
@ActiveProfiles("integration")
public abstract class AbstractParallelPriceDataextractIntegrationTest {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String blobName = "price.json";

    private static final String zippedBlobName = "price.json.gz";

    private static final String STATUS_FIELD = "status";

    private static final String RESOURCE_URL_FIELD = "resourceUrl";

    private static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";


    private static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-ongoing-response.schema.json";

    private static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    protected static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-price.schema.json";

    //private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retail?nodeId=1000";
    //private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesale?nodeId=1000";
    //private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/minPrice?nodeId=1000";
   // private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/costPrice";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private static final  String EXTRACT_NAME = "parallelPriceList";

    private RetailPrice price;


    protected abstract String getPath();


    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private RetailPriceRepository priceRepository;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    ParallelExtractProcessingConfig processingConfig;


    private List<RetailPrice> retailPrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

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

        waitForCompletion();

    }

    @Test
       public void shouldStartExtractionWhenExtractExpired() {
           givenExtractExpired();

           sendExtractRequestAndAssertStartedResponse();

           waitForCompletion();
       }

       @Test
       public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
           givenExtractStarted();

           sendExtractRequestAndAssertStartedResponse();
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

           final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

           final String sasUri = getSasUri(completedMessage);

           final ValidatableResponse blobContent =
                   when()
                           .get(sasUri)
                           .then()
                           .statusCode(HTTP_CODE_OK);
       }

        @Test
       public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
           givenFirstExtract();

           startExtraction();

           waitForCompletion();

           final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

           final String zippedSasUri = getZippedSasUri(completedMessage);

           final ValidatableResponse blobContentZipped =
                   when()
                           .get(zippedSasUri)
                           .then()
                           .statusCode(HTTP_CODE_OK);
       }


   /*      @Test
       public void shouldProvideValidZippedBlobUrlInCompletedMessageContent() throws IOException {
           givenExtractExpired();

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
           logger.info("blobContent=="+blobContent);

           assertContentValues(blobContent);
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


    protected void assertContentValues(String blobContent) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(3));
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(price);
        assertTrue((asList(prices).contains(mappedPrice)));
    }
    */
    private void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }


    private void givenFirstExtract() {
        ensureStatusEmpty();
    }


    private void givenExtractStarted() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED, getPath(),Instant.now());
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        dataExtractStatusRepository.save(dataExtractStatus);
    }


    private void givenExtractExpired() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED, getPath(),Instant.now());
        dataExtractStatusRepository.save(dataExtractStatus);
    }



    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void sendExtractRequestAndAssertStartedResponse() {
        final ValidatableResponse body =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()));
    }




    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        final ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()));
        return completedMessage;
    }

    private void waitForCompletion() {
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

            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }



    private void ensureStatusEmpty() {
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    private RetailPrice createTestRetailPrice(final String id) {
        price = PriceFactory.createSinglePriceListPrice(id, LocalDate.now().plusDays(2));
        priceRepository.save(price);
        return priceRepository.save(price);
    }

    private void assertEmptyCollection() {
        final long numOfRetailPricesBeforeTest = priceRepository.count();
        assertThat(USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    private void buildTestFixture() {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, retailPrices);
        ensureStatusEmpty();
    }

    private void createTestPrices(final int number, final String idBase, final Collection<RetailPrice> testRetailPrices) {
        for (int index = 0; index < number; index++) {
            final RetailPrice testRetailPrice = createTestRetailPrice(idBase + (index + 1));
            testRetailPrices.add(testRetailPrice);
        }
    }

    private void clearUpTestFixure() {
        deleteTestPrices();
        ensureStatusEmpty();
    }


    private void deleteTestPrices() {
        priceRepository.delete(retailPrices);
    }

    private String getSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

    private String getZippedSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(ZIPPED_RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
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


package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.*;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.when;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("acceptancetest")
public class ParallelPriceRetailAcceptanceTest extends AbstractPriceExtractAcceptanceTests  {
    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private List<RetailPrice> retailPrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-ongoing-response.schema.json";

    private static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retail?nodeId=1000";

    private static final  String EXTRACT_NAME = "parallelPriceList";

    private static final String STATUS_FIELD = "status";

    private String baseUrl = "http://localhost:";

    private static final String ZIPPED_RESOURCE_URL_FIELD = "zippedResourceUrl";

    @LocalServerPort
    private int port;

    @Autowired
    @Qualifier("retailPriceBlobContextJson")
    private DataExtractBlobContext blobContextJson;

    @Autowired
    @Qualifier("retailPriceBlobContextZipped")
    private DataExtractBlobContext blobContextZipped;

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private RetailPriceRepository priceRepository;

    @Autowired
    ParallelExtractProcessingConfig processingConfig;


    @Value("${storage.blob.resourceContext.parallelExtract.blobName}")
    String blobName;
    @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}")
    String storageAccessPolicyName;
    @Value("${storage.blob.resourceContext.parallelExtract.containerName}")
    String containerName;


    @Value("${storage.blob.resourceContext.parallelExtract.blobNameZipped}")
    String blobNameZip;
    @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}")
    String storageAccessPolicyNameZip;
    @Value("${storage.blob.resourceContext.parallelExtract.containerName}")
    String containerNameZip;


    private RetailPrice price;

    /*@Before
    public void setup() {
        setAuthentication();
        assertEmptyCollection();
        buildTestFixture();
    }

    @After
    public void teardown() {
        clearUpTestFixure();
    }
*/

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getRequestPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected DataExtractBlobContext getBlobContextJson() {

     return new DataExtractBlobContext("", storageAccessPolicyName, containerName, processingConfig);

    }



    @Override
    protected DataExtractBlobContext getZippedBlobContext() {


            return new DataExtractBlobContext("", storageAccessPolicyNameZip, containerNameZip, processingConfig);

    }

    @Override
    protected ProcessingConfig getProcessingConfig() {
        return processingConfig;
    }


    @Override
    protected  void assertEmptyCollection() {
        final long numOfRetailPricesBeforeTest = priceRepository.count();
        assertThat(USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    @Override
    protected void buildTestFixture() {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, retailPrices);
        ensureStatusEmpty();
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        /*com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(3));
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(bpPrice);
        assertTrue((asList(prices).contains(mappedPrice)));*/
    }

    @Override
    protected void assertContentValues(String blobContent) throws IOException {
        /*ObjectMapper mapper = new ObjectMapper();

        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(3));
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(bpPrice);
        assertTrue((asList(prices).contains(mappedPrice)));*/
    }

    protected void ensureStatusEmpty() {
        DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    private void createTestPrices(final int number, final String idBase, final Collection<RetailPrice> testRetailPrices) {
        for (int index = 0; index < number; index++) {
            final RetailPrice testRetailPrice = createTestRetailPrice(idBase + (index + 1));
            testRetailPrices.add(testRetailPrice);
        }
    }


    private RetailPrice createTestRetailPrice(final String id) {
        price = PriceFactory.createSinglePriceListPrice(id, LocalDate.now().plusDays(2));
        priceRepository.save(price);
        return priceRepository.save(price);
    }

   @Override
    protected void clearUpTestFixure() {
        deleteTestPrices();
        ensureStatusEmpty();
    }

    private void deleteTestPrices() {
        priceRepository.delete(retailPrices);
    }



   /* @Test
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
*/

    private void givenFirstExtract() {
        ensureStatusEmpty();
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

            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    private String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
    }

    private Instant getCurrentTime() {
        return Instant.now();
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

    private String getZippedSasUri(final ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(ZIPPED_RESOURCE_URL_FIELD);

        return URLDecoder.decode(sasUri, "UTF-8");
    }

}

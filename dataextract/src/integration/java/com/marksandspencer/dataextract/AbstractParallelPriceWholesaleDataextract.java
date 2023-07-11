package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;


public abstract class AbstractParallelPriceWholesaleDataextract extends AbstractParallelTest {

    private String baseUrl = "http://localhost:";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private List<WholesalePrice> wholesalePrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

    private WholesalePrice wholesalePrice;

    protected abstract String getDataExtractPath();

    protected abstract String getExpectedJsonPath();

    @Autowired
    private ParallelPriceIntegrationTestHelper parallelPriceIntegrationTestHelper;

    @LocalServerPort
    private int port;

    protected String getPath() {
        return baseUrl + port + getDataExtractPath();
    }

    @Autowired
    private WholesalePriceRepository wholesalePriceRepository;

    private String extractName;

    private String requestUrl;

    @Override
    public void setupTests() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        requestUrl = getPath();
        buildTestFixture();
    }

    @Override
    protected void clearUpTestFixure() {
        deleteTestPrices();
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }


    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, requestUrl);
        assertContentValues(blobContent);
    }

    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException, JSONException {
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.startExtraction(requestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
        final ValidatableResponse completedMessage = parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertCompletedResponse(requestUrl);
        final String zippedSasUri = parallelPriceIntegrationTestHelper.getZippedSasUri(completedMessage);
        final Response blobContentZipped =
                when()
                        .get(zippedSasUri)
                        .then()
                        .contentType(ContentType.JSON)
                        .statusCode(HttpStatus.SC_OK).extract().response();
        String blobContent = parallelPriceIntegrationTestHelper.extractUnZipValidateAndReturnContent(blobContentZipped);
        assertContentValues(blobContent);
    }

    protected abstract void assertContentValues(String blobContent) throws JSONException;

    protected abstract void assertContentValues(ValidatableResponse blobContent);

    @Test
    public void testEmptyCollection() {
        clearUpTestFixure();
        long numOfRetailPricesBeforeTest = wholesalePriceRepository.count();
        assertThat(parallelPriceIntegrationTestHelper.USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }


    protected void buildTestFixture() {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, wholesalePrices);
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    private void deleteTestPrices() {
        wholesalePriceRepository.deleteAll();
    }

    protected abstract void createTestPrices(final int number, final String idBase, final Collection<WholesalePrice> wholesalePrices);


}
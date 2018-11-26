package com.marksandspencer.dataextract;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.mapper.objects.PriceListByStartDate;
import com.marksandspencer.dataextract.helper.FileUtils;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.repository.GlnToPriceListCacheRepository;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import io.restassured.parsing.Parser;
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

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        {"security.basic.enabled = false"})
@ActiveProfiles("integration")
public class PriceListByStartDateDataextractIntegrationTest {

    private static final String nodeId = "1000";

    private static final String TRANSACTION_ID = "ao3289853nd43kol";

    private static final String priceList_NodeId = "21";

    private static final String storeNodeId = "1001";

    private static final int HTTP_CODE_OK = 200;

    private String baseUrl = "http://localhost:";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private static final String STORE_ID_BASE = TEST_ID_BASE + "2";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/priceListByStartDate?nodeId=1000&startDate=2010-06-04&endDate=2030-06-05";

    private List<RetailPrice> retailPrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

    private String extractName;

    private String retailRequestUrl;

    private String storePriceRequestUrl;

    private JsonNode expected;

    private String expectedId;

    private static final String FIELD_ID = "productId";

    @LocalServerPort
    private int port;

    @Autowired
    private RetailPriceRepository retailPriceRepository;

    @Autowired
    private ParallelPriceIntegrationTestHelper parallelPriceIntegrationTestHelper;

    @Autowired
    private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

    @Autowired
    private GlnToPriceListCacheRepository glnToPriceListCacheRepository;

    @Autowired
    private CacheLoader cacheLoader;



    protected String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
    }

    @Before
    public void setup() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        retailRequestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        assertEmptyCollection();
        buildTestFixture(nodeId);
        populateCacheCollection();
    }

    @After
    public void teardown() {
        clearUpTestFixure();
    }

    private void assertEmptyCollection() {
        long numOfRetailPricesBeforeTest = retailPriceRepository.count();
        assertThat(ParallelPriceIntegrationTestHelper.USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    private void expectFromFile(final String fileName) {
        expected = FileUtils.getJsonFromFile("expected-result.json");
        // expectedId = getProductId();
    }

    protected void clearUpTestFixure() {
        deleteTestPrices();
        clearCacheCollections();
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    protected void buildTestFixture(String nodeId) {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, nodeId);
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    private void deleteTestPrices() {
        retailPriceRepository.deleteAll();
    }

    private void clearCacheCollections() {
        glnToSapSiteCodeCacheRepository.deleteAll();
        glnToPriceListCacheRepository.deleteAll();
    }

    @Test
    public void shouldStartExtractionWhenFirstExtract() {
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertStartedResponse(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);

    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        parallelPriceIntegrationTestHelper.givenExtractExpired(extractName, retailRequestUrl, TRANSACTION_ID);
        parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertStartedResponse(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        parallelPriceIntegrationTestHelper.givenExtractStarted(extractName, retailRequestUrl, TRANSACTION_ID);
        parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertStartedResponse(retailRequestUrl);
    }


    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.startExtraction(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
        parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertCompletedResponse(retailRequestUrl);
    }

    @Test
    public void shouldProvideValidBlobUrlPriceListByStartDateInCompletedMessage() throws UnsupportedEncodingException {
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedPriceListByStartDateMessage(extractName, baseUrl + port + "/api/prices/v1/dataextract/priceListByStartDate?nodeId=1000&startDate=2010-06-04&endDate=2030-06-05");
        expectFromFile("");


        PriceListByStartDate[] priceListByStartDate = blobContent
                .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                .extract().as(PriceListByStartDate[].class);
        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.convertValue(priceListByStartDate, JsonNode.class);
        assertEquals(expected, node);
    }

   /* @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.startExtraction(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
        final ValidatableResponse completedMessage = parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertCompletedResponse(retailRequestUrl);
        final String zippedSasUri = parallelPriceIntegrationTestHelper.getZippedSasUri(completedMessage);
        final Response blobContentZipped =
                when()
                        .get(zippedSasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK).extract().response();
        String blobContent = parallelPriceIntegrationTestHelper.extractUnZipValidateAndReturnContent(blobContentZipped);
        assertContentValues(blobContent);
    }


    protected abstract void assertContentValues(ValidatableResponse blobContent);

    protected abstract void assertContentValues(String blobContent) throws IOException;

    protected abstract void createTestPrices(final int number, final String idBase, String nodeId);

    protected abstract void createTestStorePricesAndRetailPrice(final int number, final String idBase, final String nodeId, final String storeId);
*/

    protected void createTestPrices(final int number, final String idBase, String nodeId) {
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            retailPriceRepository.save(price);
        }
    }

    private void populateCacheCollection() {
        populateGlnToPriceListCache();
        cacheLoader.refresh();
    }

    private void populateGlnToPriceListCache() {
        GlnToPriceListCache glnToPriceListCache = new GlnToPriceListCache();
        glnToPriceListCache.setId("1001");
        glnToPriceListCache.setValue("21");
        glnToPriceListCacheRepository.save(glnToPriceListCache);
    }
}
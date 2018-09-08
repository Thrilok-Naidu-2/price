package com.marksandspencer.dataextract;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.repository.GlnToPriceListCacheRepository;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import com.marksandspencer.utils.raml.RamlValidator;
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
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.when;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        { "security.basic.enabled = false"})
@ActiveProfiles("integration")
public class ParallelPriceRetailDeltaDataextractIntegrationTest {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retail/deltas?nodeId=1000&includeStorePrice=false&updatedSince=2018-09-02";

    private static final String DATA_EXTRACT_PATH_STORE_PRICE = "/api/prices/v1/dataextract/retail/deltas?nodeId=21&includeStorePrice=true&updatedSince=2018-09-02";

    private static final String nodeId = "1000";

    private static final String priceList_NodeId = "21";

    private static final String storeId = "5526";

    private static final int HTTP_CODE_OK = 200;

    private String baseUrl = "http://localhost:";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private static final String STORE_ID_BASE = TEST_ID_BASE + "2";

    private static final String RAML_FOLDER_PATH = "contract/raml/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private List<RetailPrice> retailPrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

    private String extractName;

    private String retailRequestUrl;

    private String storePriceRequestUrl;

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
        storePriceRequestUrl = getStorePricePath();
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

    protected String getStorePricePath() {
        return baseUrl + port + DATA_EXTRACT_PATH_STORE_PRICE;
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

    protected void buildAdditionalTestFixtureForStorePrice(String nodeId, String storeId) {
        createTestDeltaStorePricesAndRetailPrice(NUM_OF_RETAIL_PRICES, STORE_ID_BASE, nodeId, storeId);
    }

    private void deleteTestPrices() {
        retailPriceRepository.deleteAll();
    }

    private void clearCacheCollections() {
        glnToSapSiteCodeCacheRepository.deleteAll();
        glnToPriceListCacheRepository.deleteAll();
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
    }

    @Test
    public void shouldStartExtractionWhenFirstExtract() {
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertStartedResponse(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);

    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        parallelPriceIntegrationTestHelper.givenExtractExpired(extractName, retailRequestUrl);
        parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertStartedResponse(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        parallelPriceIntegrationTestHelper.givenExtractStarted(extractName, retailRequestUrl);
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
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, retailRequestUrl);
        assertContentValues(blobContent);
    }

  /*  @Test //need to fix the bug
    public void shouldProvideValidBlobUrlInCompletedMessageForStorePrice() throws UnsupportedEncodingException {
        deleteTestPrices(); //clearing up the price collection
        buildAdditionalTestFixtureForStorePrice(priceList_NodeId, storeId);
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, storePriceRequestUrl);
        assertContentValues(blobContent);
    }*/

    @Test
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


    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(1));

        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(2));
        assertTrue((asList(prices).contains(mappedPrice)));
    }


    protected void assertContentValues(String blobContent) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                mapper.readValue(blobContent, com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(1));
        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(2));
        assertTrue((asList(prices).contains(mappedPrice)));
    }

    private void createTestPrices(final int number, final String idBase, String nodeId) {
        LocalDate dateAfter = LocalDate.parse("2018-08-31");
        Instant instantUpdated;
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId);
            dateAfter = dateAfter.plusDays(index);
            instantUpdated = dateAfter.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
            price.getPriceHierarchies().get(0).setLastUpdated(instantUpdated);
            retailPriceRepository.save(price);
        }
    }

    private void createTestDeltaStorePricesAndRetailPrice(final int number, final String idBase, final String nodeId, final String storeId) {
        LocalDate dateAfter = LocalDate.parse("2018-08-31");
        Instant instantUpdated;
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createPriceListPriceAndStorePrice(idBase + (index + 1), nodeId, storeId);
            dateAfter = dateAfter.plusDays(index);
            instantUpdated = dateAfter.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
            price.getPriceHierarchies().get(0).setLastUpdated(instantUpdated);
            retailPriceRepository.save(price);
        }
    }

    private void populateCacheCollection() {
        populateGlnToPriceListCache();
        populateGlnToSapSiteCodeCache();
        cacheLoader.refresh();
    }

    private void populateGlnToPriceListCache() {
        GlnToPriceListCache glnToPriceListCache = new GlnToPriceListCache();
        glnToPriceListCache.setId("1001");
        glnToPriceListCache.setValue("21");
        glnToPriceListCacheRepository.save(glnToPriceListCache);
    }

    private void populateGlnToSapSiteCodeCache() {
        GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache.setId("1001");
        glnToSapSiteCodeCache.setValue("5526");
        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
    }

}
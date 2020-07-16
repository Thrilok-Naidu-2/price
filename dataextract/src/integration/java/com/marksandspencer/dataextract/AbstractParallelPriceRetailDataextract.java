package com.marksandspencer.dataextract;


import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.helper.FileUtils;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToOrganisationCache;
import com.marksandspencer.utils.middleware.domain.GlnToPriceListCache;
import com.marksandspencer.utils.middleware.repository.GlnToOrganisationCacheRepository;
import com.marksandspencer.utils.middleware.repository.GlnToPriceListCacheRepository;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.LocalServerPort;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.when;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;


public abstract class AbstractParallelPriceRetailDataextract extends AbstractParallelTest {

    private static final String nodeId = "1000";

    private static final String TRANSACTION_ID = "ao3289853nd43kol";

    private static final String priceList_NodeId = "21";

    private static final String storeNodeId = "1001";

    private static final String storeNodeId1 = "1002";

    private String baseUrl = "http://localhost:";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private static final String STORE_ID_BASE = TEST_ID_BASE + "2";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String EXPECTED_JSON_TPR = "retailprice_tpr_extract.json";

    private List<RetailPrice> retailPrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

    private String extractName;

    private String retailRequestUrl;

    private String storePriceRequestUrl;

    private String storeOrganizationPriceRequestUrl;

    private String salePriceUrl;

    protected abstract String getDataExtractPath();

    protected abstract String getDataExtractStorePath();

    protected abstract String getDataExtractStoreOrganizationPath();

    protected abstract String getDataExtractSalesPricePath();

    protected abstract String getExpectedJsonPath();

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
    private GlnToOrganisationCacheRepository glnToOrganisationCacheRepository;

    @Autowired
    private CacheLoader cacheLoader;

    @Mock
    Appender<ILoggingEvent> appender;

    @Captor
    ArgumentCaptor<ILoggingEvent> captor;

    protected String getPath() {
        return baseUrl + port + getDataExtractPath();
    }

    @Override
    public void setupTests() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        retailRequestUrl = getPath();
        storePriceRequestUrl = getStorePricePath();
        storeOrganizationPriceRequestUrl = getStoreOrganizationPriceRequestUrlPricePath();
        salePriceUrl = getSalesPricePath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        buildTestFixture(nodeId);
        populateCacheCollection();
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.addAppender(appender);
    }


    protected String getStoreOrganizationPriceRequestUrlPricePath() {
        return baseUrl + port + getDataExtractStoreOrganizationPath();
    }

    protected String getStorePricePath() {
        return baseUrl + port + getDataExtractStorePath();
    }

    protected String getSalesPricePath() {
        return baseUrl + port + getDataExtractSalesPricePath();
    }

    @Override
    protected void clearUpTestFixure() {
        deleteTestPrices();
        clearCacheCollections();
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    protected void buildTestFixture(String nodeId) {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, nodeId);
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    protected void buildAdditionalTestFixtureForStorePrice(String nodeId, String storeNodeId) {
        createTestStorePricesAndRetailPrice(NUM_OF_RETAIL_PRICES, STORE_ID_BASE, nodeId, storeNodeId);
    }

    protected void buildTestFixtureForMultiUomPrice(String nodeId, String storeNodeId) {
        createMultiUomTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, nodeId);
    }

    protected void buildTestPricesForSalePrice(String nodeId) {
        createTestPricesForSalePrice(NUM_OF_RETAIL_PRICES + 1, RETAIL_ID_BASE, nodeId);
    }

    private void deleteTestPrices() {
        retailPriceRepository.deleteAll();
    }

    private void clearCacheCollections() {
        glnToSapSiteCodeCacheRepository.deleteAll();
        glnToPriceListCacheRepository.deleteAll();
        glnToOrganisationCacheRepository.deleteAll();

    }

   /* @Test need to fix this test as deref was adding optional field as required field and hence it was failing the raml validation
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
    }*/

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
        parallelPriceIntegrationTestHelper.givenExtractStarted(extractName, getDataExtractPath(), TRANSACTION_ID);
        parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertInProgressResponse(retailRequestUrl);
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

    @Test //need to fix the bug
    public void shouldProvideValidBlobUrlInCompletedMessageForSalePrice() throws UnsupportedEncodingException {
        deleteTestPrices(); //clearing up the price collection
        buildTestPricesForSalePrice(nodeId);
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, salePriceUrl);
        assertContentValuesForSalePrice(blobContent, nodeId);
    }

    @Test //need to fix the bug
    public void shouldProvideValidBlobUrlInCompletedMessageForStorePrice() throws UnsupportedEncodingException {
        deleteTestPrices(); //clearing up the price collection
        buildAdditionalTestFixtureForStorePrice(priceList_NodeId, storeNodeId);
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, storePriceRequestUrl);
        assertContentValues(blobContent);
    }

    @Test //need to fix the bug
    public void shouldProvideValidBlobUrlInCompletedMessageForStoreOrganizationPrice() throws UnsupportedEncodingException {
        deleteTestPrices(); //clearing up the price collection
        buildAdditionalTestFixtureForStorePrice(nodeId, storeNodeId1);
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, storeOrganizationPriceRequestUrl);
        assertContentValues(blobContent);
    }

    @Test //need to fix the bug
    public void shouldProvideValidBlobUrlForMulitUomPriceInCompletedMessage() throws IOException {
        deleteTestPrices(); //clearing up the price collection
        buildTestFixtureForMultiUomPrice(nodeId, storeNodeId);
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.startExtraction(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
        final ValidatableResponse completedMessage = parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertCompletedResponse(retailRequestUrl);
        final String zippedSasUri = parallelPriceIntegrationTestHelper.getZippedSasUri(completedMessage);
        final Response blobContentZipped =
                when()
                        .get(zippedSasUri)
                        .then()
                        .statusCode(HttpStatus.SC_OK).extract().response();
        String blobContent = parallelPriceIntegrationTestHelper.extractUnZipValidateAndReturnContent(blobContentZipped);
        assertActualIsExpected(blobContent);
        try {
            TimeUnit.SECONDS.sleep(130);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        final String expectedWarning = "DataExtract pods is Running";
        Assert.assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.INFO.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(expectedWarning::equals)
        );
    }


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
                        .statusCode(HttpStatus.SC_OK).extract().response();
        String blobContent = parallelPriceIntegrationTestHelper.extractUnZipValidateAndReturnContent(blobContentZipped);
        assertContentValues(blobContent);
    }

    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessageWithTprDetails() throws IOException {
        deleteTestPrices(); //clearing up the price collection
        buildAdditionalTestFixtureForStorePrice(nodeId, storeNodeId1);
        String retailRequestUrlForTpr = baseUrl + port + "/api/prices/v1/dataextract/retail?nodeId=23&includeStorePrice=true";
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.startExtraction(retailRequestUrlForTpr);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
        final ValidatableResponse completedMessage = parallelPriceIntegrationTestHelper.sendExtractRequestAndAssertCompletedResponse(retailRequestUrlForTpr);
        final String zippedSasUri = parallelPriceIntegrationTestHelper.getZippedSasUri(completedMessage);
        final Response blobContentZipped =
                when()
                        .get(zippedSasUri)
                        .then()
                        .statusCode(HttpStatus.SC_OK).extract().response();
        String blobContent = parallelPriceIntegrationTestHelper.extractUnZipValidateAndReturnContent(blobContentZipped);
        assertTprContentValues(blobContent);
    }


    protected abstract void assertContentValues(ValidatableResponse blobContent);

    protected abstract void assertContentValues(String blobContent) throws IOException;

    protected abstract void assertActualIsExpected(String blobContent) throws IOException;

    protected abstract void createTestPrices(final int number, final String idBase, String nodeId);

    protected abstract void createTestPricesForSalePrice(final int number, final String idBase, String nodeId);

    protected abstract void createTestStorePricesAndRetailPrice(final int number, final String idBase, final String nodeId, final String storeId);

    protected abstract void createMultiUomTestPrices(final int number, final String idBase, final String nodeId);

    private void populateCacheCollection() {
        populateGlnToPriceListCache();
        populateGlnToOrganizationCache();
        cacheLoader.refresh();
    }

    private void populateGlnToPriceListCache() {
        GlnToPriceListCache glnToPriceListCache = new GlnToPriceListCache();
        glnToPriceListCache.setId("1001");
        glnToPriceListCache.setValue("21");
        glnToPriceListCacheRepository.save(glnToPriceListCache);
        GlnToPriceListCache glnToPriceListCache1 = new GlnToPriceListCache();
        glnToPriceListCache1.setId("1003");
        glnToPriceListCache1.setValue("23");
        glnToPriceListCacheRepository.save(glnToPriceListCache1);
    }

    private void populateGlnToOrganizationCache() {
        GlnToOrganisationCache glnToOrganisationCache = new GlnToOrganisationCache();
        glnToOrganisationCache.setId("1002");
        glnToOrganisationCache.setValue("1000");
        glnToOrganisationCacheRepository.save(glnToOrganisationCache);
    }

    @Test
    public void testEmptyCollection() {
        clearUpTestFixure();
        long numOfRetailPricesBeforeTest = retailPriceRepository.count();
        assertThat(ParallelPriceIntegrationTestHelper.USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    protected void assertTprContentValues(String blobContent) throws IOException {
        String expected = FileUtils.getJsonFromFile(EXPECTED_JSON_TPR).toString();
        JSONAssert.assertEquals(expected, blobContent, JSONCompareMode.NON_EXTENSIBLE);
    }

    protected void assertContentValuesForSalePrice(ValidatableResponse blobContent, String nodeId) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);
        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        for (Iterator<RetailPrice> retailPriceIterator = retailPrices.iterator(); retailPriceIterator.hasNext();) {
            RetailPrice retailPrice = retailPriceIterator.next();
            boolean isExpectedNodeIdExists = false;
            for (PriceHierarchy priceHierarchy : retailPrice.getPriceHierarchies()) {
                if (StringUtils.equals(nodeId, priceHierarchy.getNodeId())) {
                    isExpectedNodeIdExists = true;
                }
            }
            if (!isExpectedNodeIdExists) {
                retailPriceIterator.remove();
            }
        }
        assertThat(prices.length, equalTo(retailPrices.size()));
        for (RetailPrice retailPrice : retailPrices) {
            com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrice, PriceEnums.PriceType.SALE_PRICE);
            assertTrue((asList(prices).contains(mappedPrice)));
        }


    }
}
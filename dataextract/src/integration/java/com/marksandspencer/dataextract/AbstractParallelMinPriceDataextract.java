package com.marksandspencer.dataextract;


import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import io.restassured.response.ValidatableResponse;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.LocalServerPort;

import java.io.UnsupportedEncodingException;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

public abstract class AbstractParallelMinPriceDataextract extends AbstractParallelTest {

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;

    protected abstract String getDataExtractPath();

    protected String getPath() {
        return baseUrl + port + getDataExtractPath();
    }

    private static final String nodeId = "A9";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private RetailPrice price;

    private String extractName;

    private String minPriceRequestUrl;

    @Autowired
    private RetailPriceRepository retailPriceRepository;

    @Autowired
    private ParallelPriceIntegrationTestHelper parallelPriceIntegrationTestHelper;

    @Override
    public void setupTests() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        minPriceRequestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        buildTestFixture(nodeId);
    }


    @Test
    public void testEmptyCollection() {
        clearUpTestFixure();
        long numOfRetailPricesBeforeTest = retailPriceRepository.count();
        assertThat(ParallelPriceIntegrationTestHelper.USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    @Override
    protected void clearUpTestFixure() {
        deleteTestPrices();
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    protected void buildTestFixture(String nodeId) {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, nodeId);
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    private void deleteTestPrices() {
        retailPriceRepository.deleteAll();
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessageForMinPrice() throws UnsupportedEncodingException {
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, minPriceRequestUrl);
        assertContentValues(blobContent);
    }

    protected abstract void assertContentValues(ValidatableResponse blobContent);

    protected abstract void createTestPrices(final int number, final String idBase, String nodeId);

}


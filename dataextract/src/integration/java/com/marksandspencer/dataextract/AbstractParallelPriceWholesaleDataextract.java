package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import org.springframework.test.context.junit.jupiter.SpringExtension;



import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        { "security.basic.enabled = false"})
@DirtiesContext
@ActiveProfiles("integration")
public abstract class AbstractParallelPriceWholesaleDataextract {

    private String baseUrl = "http://localhost:";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private List<WholesalePrice> wholesalePrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

    private WholesalePrice wholesalePrice;

    protected abstract String getDataExtractPath();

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

    @BeforeEach
    public void setup() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        requestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        assertEmptyCollection();
        buildTestFixture();
    }

    @AfterEach
    public void teardown() {
        clearUpTestFixure();
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedMessage(extractName, requestUrl);
        assertContentValues(blobContent);
    }

    protected void assertEmptyCollection() {
        long numOfRetailPricesBeforeTest = wholesalePriceRepository.count();
        assertThat(parallelPriceIntegrationTestHelper.USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    protected void clearUpTestFixure() {
        deleteTestPrices();
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    protected void buildTestFixture() {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, wholesalePrices);
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    private void deleteTestPrices() {
        wholesalePriceRepository.deleteAll();
    }

    protected abstract void createTestPrices(final int number, final String idBase, final Collection<WholesalePrice> wholesalePrices);

    protected abstract void assertContentValues(ValidatableResponse blobContent);
}
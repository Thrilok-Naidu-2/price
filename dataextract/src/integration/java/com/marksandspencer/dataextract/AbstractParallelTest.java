package com.marksandspencer.dataextract;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        {"security.basic.enabled = false"})
@ActiveProfiles("integration")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public abstract class AbstractParallelTest {

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private String extractName;

    private String nodeId;

    private String minPriceRequestUrl;

    private String baseUrl = "http://localhost:";

    private String retailRequestUrl;

    private String storePriceRequestUrl;

    @LocalServerPort
    private int port;

    @Autowired
    private ParallelPriceIntegrationTestHelper parallelPriceIntegrationTestHelper;

    /*protected abstract void createTestPrices(final int number, final String idBase, String nodeId);

    protected abstract String getDataExtractPath();

    protected abstract String getNodeId();*/

    //protected abstract String getDataExtractStorePath();

    protected abstract void setupTests();

    protected abstract void clearUpTestFixure();

    /*protected String getPath() {
        return baseUrl + port + getDataExtractPath();
    }*/

    @Before
    public void setup() {
        //common
       /* extractName = parallelPriceIntegrationTestHelper.getExtractName();
        minPriceRequestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        nodeId = getNodeId();
        // assertEmptyCollection();

        //retail
        retailRequestUrl = getPath();
        storePriceRequestUrl = getStorePricePath();
        populateCacheCollection();
        buildTestFixture(nodeId);*/

    setupTests();

    }

    @After
    public void teardown() {
        clearUpTestFixure();

    }

   /* protected void buildTestFixture(String nodeId) {
        createTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, nodeId);
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    protected String getStorePricePath() {
        return baseUrl + port + getDataExtractStorePath();
    }*/
}

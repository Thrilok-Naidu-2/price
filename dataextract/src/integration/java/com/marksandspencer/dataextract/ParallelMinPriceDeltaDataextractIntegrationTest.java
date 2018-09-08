package com.marksandspencer.dataextract;


import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.parsing.Parser;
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

import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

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
public class ParallelMinPriceDeltaDataextractIntegrationTest {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/minPrice/deltas?nodeId=A9&updatedSince=2018-09-02";

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;

    protected String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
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

    @Before
    public void setup() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        minPriceRequestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        assertEmptyCollection();
        buildTestFixture(nodeId);
    }

    @After
    public void teardown() {
        clearUpTestFixure();
    }

    private void assertEmptyCollection() {
        long numOfRetailPricesBeforeTest = retailPriceRepository.count();
        assertThat(ParallelPriceIntegrationTestHelper.USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    protected void clearUpTestFixure() {
        deleteTestPrices();
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }

    protected void buildTestFixture(String nodeId) {
        createDeltaTestPrices(NUM_OF_RETAIL_PRICES, RETAIL_ID_BASE, nodeId);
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

    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice[].class);

        assertThat(prices.length, equalTo(1));

        List<RetailPrice> retailPrices = retailPriceRepository.findAll();
        System.out.print("***********Prices From DB*************" + retailPrices.get(0));
        System.out.print("***********Prices From DB*************" + retailPrices.get(1));
        System.out.print("***********Prices From DB*************" + retailPrices.get(2));
        com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = PriceMapper.mapRetailPrice(retailPrices.get(2));
        System.out.print("***********Prices From DataExtract*************" + prices[0]);
        assertTrue((asList(prices).contains(mappedPrice)));
    }

    private void createDeltaTestPrices(final int number, final String idBase, String nodeId) {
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

}
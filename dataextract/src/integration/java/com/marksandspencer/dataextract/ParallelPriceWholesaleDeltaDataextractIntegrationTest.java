package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.WholesalePriceRepository;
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
import java.util.ArrayList;
import java.util.Collection;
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
public class ParallelPriceWholesaleDeltaDataextractIntegrationTest {

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesale/deltas?nodeId=88&updatedSince=2018-09-02T00:00:00.000Z";

    private String baseUrl = "http://localhost:";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private List<WholesalePrice> wholesalePrices = new ArrayList<>(NUM_OF_RETAIL_PRICES);

    private WholesalePrice wholesalePrice;

    @Autowired
    private ParallelPriceIntegrationTestHelper parallelPriceIntegrationTestHelper;

    @LocalServerPort
    private int port;

    protected String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
    }

    @Autowired
    private WholesalePriceRepository wholesalePriceRepository;

    private String extractName;

    private String requestUrl;

    @Before
    public void setup() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        requestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        assertEmptyCollection();
        buildTestFixture();
    }

    @After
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

    private void createTestPrices(final int number, final String idBase, final Collection<WholesalePrice> wholesalePrices) {
        for (int index = 0; index < number; index++) {
            final WholesalePrice testWholesalePrice = createTestWholesalePrice(idBase + (index + 1), index);
            wholesalePrices.add(testWholesalePrice);
        }
    }

    private WholesalePrice createTestWholesalePrice(final String id, int index) {
        LocalDate dateAfter = LocalDate.parse("2018-08-31");
        Instant instantUpdated;
        wholesalePrice = PriceFactory.createDefaultWholesalePrice(id, LocalDate.now().plusDays(2));
        dateAfter = dateAfter.plusDays(index);
        instantUpdated = dateAfter.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
        wholesalePrice.getPriceHierarchies().get(0).setLastUpdated(instantUpdated);
        return wholesalePriceRepository.save(wholesalePrice);
    }

    protected void assertContentValues(ValidatableResponse blobContent) {
        com.marksandspencer.dataextract.domain.mapper.objects.Price[] prices =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice[].class);

        assertThat(prices.length, equalTo(1));

        List<WholesalePrice> wholesalePrices = wholesalePriceRepository.findAll();
        com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = PriceMapper.mapWholesalePrice(wholesalePrices.get(2));
        assertTrue((asList(prices).contains(mappedPrice)));
    }

}
package com.marksandspencer.dataextract;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.mapper.objects.PriceListByStartDate;
import com.marksandspencer.dataextract.helper.FileUtils;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;


import com.marksandspencer.dataextract.testdata.PriceFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.Response;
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


import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.time.LocalDate;

import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        { "security.basic.enabled = false"})
@DirtiesContext
@ActiveProfiles("integration")
public class PriceListByStartDateDataextractIntegrationTest {

    private static final String nodeId = "1000";

    private static final String nodeId1 = "21";

    private static final String nodeId2 = "05";

    private static final int HTTP_CODE_OK = 200;

    private String baseUrl = "http://localhost:";

    private static final int NUM_OF_RETAIL_PRICES = 3;

    private static final String TEST_ID_BASE = "0000";

    private static final String RETAIL_ID_BASE = TEST_ID_BASE + "1";

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected-result.json";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/priceListByStartDate/ORGANISATION?nodeId=1000&startDate=2018-08-31&endDate=2018-09-04";

    private String extractName;

    private String retailRequestUrl;

    private JsonNode expected;

    @LocalServerPort
    private int port;

    @Autowired
    private RetailPriceRepository retailPriceRepository;

    @Autowired
    private ParallelPriceIntegrationTestHelper parallelPriceIntegrationTestHelper;

    protected String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
    }

    @BeforeEach
    public void setup() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        retailRequestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        assertEmptyCollection();
        buildTestFixture(nodeId);
    }

    @AfterEach
    public void teardown() {
        clearUpTestFixure();
    }


    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        ValidatableResponse blobContent = parallelPriceIntegrationTestHelper.getBlobContentForCompletedPriceListByStartDateMessage(extractName, retailRequestUrl);
        assertContentValues(blobContent);
    }

    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
        parallelPriceIntegrationTestHelper.givenFirstExtract(extractName);
        parallelPriceIntegrationTestHelper.startExtraction(retailRequestUrl);
        parallelPriceIntegrationTestHelper.waitForCompletion(extractName);
        final ValidatableResponse completedMessage = parallelPriceIntegrationTestHelper.sendPriceListByStartDateRequestAssertCompletedResponse(retailRequestUrl);
        final String zippedSasUri = parallelPriceIntegrationTestHelper.getZippedSasUri(completedMessage);
        final Response blobContentZipped =
                when()
                        .get(zippedSasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK).extract().response();
        String blobContent = parallelPriceIntegrationTestHelper.extractUnZipPriceListByStartDateAndReturnContent(blobContentZipped);
        assertContentValues(blobContent);
    }

    private void assertEmptyCollection() {
        long numOfRetailPricesBeforeTest = retailPriceRepository.count();
        assertThat(ParallelPriceIntegrationTestHelper.USAGE_MESSAGE, numOfRetailPricesBeforeTest, is(0L));
    }

    private void expectFromFile(final String fileName) {
        expected = FileUtils.getJsonFromFile(fileName);
    }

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

    protected void assertContentValues(ValidatableResponse blobContent) {
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);
        PriceListByStartDate[] priceListByStartDate = blobContent
                .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                .extract().as(PriceListByStartDate[].class);
        ObjectMapper mapper = new ObjectMapper();
        JsonNode priceListBystartDate = mapper.convertValue(priceListByStartDate, JsonNode.class);
        assertEquals(expected, priceListBystartDate);
    }


    protected void assertContentValues(String blobContent) throws IOException {
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);
        ObjectMapper mapper = new ObjectMapper();
        JsonNode priceListBystartDate = mapper.readTree(blobContent);
        assertEquals(expected, priceListBystartDate);
    }

    protected void createTestPrices(final int number, final String idBase, String nodeId) {
        LocalDate validFrom = LocalDate.parse("2018-08-31");
        LocalDate validFrom1 = LocalDate.parse("2018-08-31");
        for (int index = 0; index < number; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            validFrom = validFrom.plusDays(index);
            price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().get(0).setValidFrom(validFrom);
            price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().get(0).setValidTo(validFrom);
            retailPriceRepository.save(price);
        }
        for (int index = number; index < number + 3; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId1, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            validFrom = validFrom.plusDays(index);
            price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().get(0).setValidFrom(validFrom);
            retailPriceRepository.save(price);
        }
        for (int index = number + 3; index < number + 3; index++) {
            RetailPrice price = PriceFactory.createSinglePriceListPrice(idBase + (index + 1), nodeId2, PriceEnums.ConditionType.TPR, PriceEnums.ConditionTypeSap.VKP0);
            validFrom1 = validFrom.plusDays(index);
            price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getVka0PriceInfoList().get(0).setValidFrom(validFrom);
            retailPriceRepository.save(price);
        }
    }
}
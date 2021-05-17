package com.marksandspencer.price;

import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseBodyDifference;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseDifference;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import java.io.IOException;

import static com.marksandspencer.utils.backwardcompatibility.compare.ResponseDiffUtil.compareResponses;
import static com.marksandspencer.utils.string.StringUtil.isNullOrEmpty;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
public class RegressionTest {

    private static final String GET_ADMIN_PRICE_BY_PRODUCT_ID = "/api/prices/v1/admin/000000060121084006";

    private static final String GET_CURRENT_PRICE_BY_PRODUCT_ID = "/api/prices/v1/currentRetailPrice/000000000020001221/5012068029300";

    private static final String GET_MIN_PRICE_BY_PRODUCT_ID_AND_START_DATE_AND_END_DATE_AND_PRICE_HIERARCHY = "/api/prices/v1/minPrice/000000000020001221/STORE/5012068029300";

    private static final String GET_PRICE_LIST_BY_LAST_UPDATED_DATE = "/api/prices/v1/priceListByLastUpdatedDate";

    private static final String GET_PRICE_LIST_BY_START_DATE = "/api/prices/v1/priceListByStartDate/STORE/5012068029300";

    private static final String GET_FUTURE_PRICE_BY_START_DATE = "/api/prices/v1/priceListByStartDate/STORE/5012068029300";

    private static final String GET_PRICE_BY_PRODUCT_ID_AND_START_DATE_AND_END_DATE_AND_PRICE_HIERARCHY = "/api/prices/v1/retailPrice/000000000020001221/STORE/5012068029300";

    private static final String GET_PRICE_BY_PRODUCT_ID = "/api/prices/v1/000000000021002542";

    private static final String GET_WHOLESALE_PRICE_BY_PRODUCT_ID_AND_NODE_ID = "/api/prices/v1/wholesalePrice/000000060186570001/PRICELIST/44";

    private static final String POST_LAST_RETAIL_PRICE_BY_PRODUCT_ID = "/api/prices/v1/currentRetailPrice/PRICELIST/02";

    private static final String POST_PRICES_BY_LEVEL_AND_NODE_ID = "/api/prices/v1/retailPrice/PRICELIST/02";

    private static final String POST_WHOLESALE_PRICES_BY_LEVEL_AND_NODE_ID = "/api/prices/v1/wholesalePrice/PRICELIST/44";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String BODY_POST_PRODUCT_ID_JSON = "{\"productIds\": [\"000000000020001221\",\"000000000020001222\"]}";

    private static final String BODY_POST_PRODUCT_IDS_JSON = "{\"productIds\": [\"000000060186570001\",\"000000060273133001\"]}";

    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;

    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = priceConfig.getEndpoint() + ":" + port;
    }

    @Test
    void shouldGetAdminPriceByProductIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_ADMIN_PRICE_BY_PRODUCT_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_ADMIN_PRICE_BY_PRODUCT_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetCurrentPriceByProductIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).queryParam("date", "2019-10-25").get(path + GET_CURRENT_PRICE_BY_PRODUCT_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).queryParam("date", "2019-10-25").get(path + GET_CURRENT_PRICE_BY_PRODUCT_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetMinPriceByProductIdAndStartDateAndEndDateAndPriceHierarchyBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_MIN_PRICE_BY_PRODUCT_ID_AND_START_DATE_AND_END_DATE_AND_PRICE_HIERARCHY);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_MIN_PRICE_BY_PRODUCT_ID_AND_START_DATE_AND_END_DATE_AND_PRICE_HIERARCHY);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetPriceListByLastUpdatedDateBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRICE_LIST_BY_LAST_UPDATED_DATE);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRICE_LIST_BY_LAST_UPDATED_DATE);
        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetPriceListByStartDateBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).queryParam("startDate", "2019-10-25").queryParam("endDate", "2019-10-26").get(path + GET_PRICE_LIST_BY_START_DATE);
        Response primaryResponse = given().config(relaxedValidationConfig).queryParam("startDate", "2019-10-25").queryParam("endDate", "2019-10-26").get(primaryHost + GET_PRICE_LIST_BY_START_DATE);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetFuturePriceByStartDateBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).queryParam("startDate", "2019-10-25").queryParam("endDate", "2019-10-26").get(path + GET_FUTURE_PRICE_BY_START_DATE);
        Response primaryResponse = given().config(relaxedValidationConfig).queryParam("startDate", "2019-10-25").queryParam("endDate", "2019-10-26").get(primaryHost + GET_FUTURE_PRICE_BY_START_DATE);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetPriceByProductIdAndStartDateAndEndDateAndPriceHierarchyBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRICE_BY_PRODUCT_ID_AND_START_DATE_AND_END_DATE_AND_PRICE_HIERARCHY);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRICE_BY_PRODUCT_ID_AND_START_DATE_AND_END_DATE_AND_PRICE_HIERARCHY);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetPriceByProductIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PRICE_BY_PRODUCT_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PRICE_BY_PRODUCT_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetWholesalePriceByProductIdAndNodeIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_WHOLESALE_PRICE_BY_PRODUCT_ID_AND_NODE_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_WHOLESALE_PRICE_BY_PRODUCT_ID_AND_NODE_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldPostLastRetailPriceByProductIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_ID_JSON).post(path + POST_LAST_RETAIL_PRICE_BY_PRODUCT_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_ID_JSON).post(primaryHost + POST_LAST_RETAIL_PRICE_BY_PRODUCT_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldPostPricesByLevelAndNodeIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_ID_JSON).post(path + POST_PRICES_BY_LEVEL_AND_NODE_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_ID_JSON).post(primaryHost + POST_PRICES_BY_LEVEL_AND_NODE_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldPostWholesalePricesByLevelAndNodeIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_IDS_JSON).post(path + POST_WHOLESALE_PRICES_BY_LEVEL_AND_NODE_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_PRODUCT_IDS_JSON).post(primaryHost + POST_WHOLESALE_PRICES_BY_LEVEL_AND_NODE_ID);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    private void assertBackwardsCompatibility(final ResponseDifference responseDifference) {
        ResponseBodyDifference responseBodyDifference = responseDifference.getResponseBodyDiff();
        if (!isEmpty(responseBodyDifference.getEntriesOnlyOnCandidate())) {
            System.out.println("Warning, Entries Only On Candidate: " + responseBodyDifference.getEntriesOnlyOnCandidate());
        }
        assertAll(
                () -> assertThat("HTTP status:" + responseDifference.getStatusDiff(), isNullOrEmpty(responseDifference.getStatusDiff())),
                () -> assertThat("Entries only on primary:" + responseBodyDifference.getEntriesOnlyOnPrimary(), isEmpty(responseBodyDifference.getEntriesOnlyOnPrimary())),
                () -> assertThat("Entries differing:" + responseBodyDifference.getEntriesDiffering(), isEmpty(responseBodyDifference.getEntriesDiffering()))
        );
    }
}

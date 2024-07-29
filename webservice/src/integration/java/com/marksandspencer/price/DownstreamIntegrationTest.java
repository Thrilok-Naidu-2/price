

package com.marksandspencer.price;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.middleware.repository.GlnToSapSiteCodeCacheRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.CoreMatchers.containsString;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */


@ExtendWith(SpringExtension.class)
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class DownstreamIntegrationTest {

    public static final String V1 = "v1/";

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private WholesalePriceRepository wholesalePriceRepository;

    @Autowired
    private CacheLoader cacheLoader;

    @Autowired
    private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

    @LocalServerPort
    private int port;

    private String path;

    private static final String PATH_POST_LABEL_TYPE = "admin/labelType/";

    private static final String BODY_POST_LABEL_TYPE_JSON = "{\"labelType\": \"J\"}";

    private static final String CONTRACT_RAML_RESPONSES_SUCCESS_JSON = "contract/raml/common/common-success-response.schema.json";

    private int initialData;

    private String currentServiceUri = "currentRetailPrice/";

    private String currentServiceWithoutDateUri = "retail-prices/products/";

    private String nodeValue = "/nodes/";

    private String currentPrice = "/current-price";

    private String wholesalePriceUri = "wholesalePrice/";

    private String currentPriceDate = "?" + "date=" + "2017-04-08";

    private String lastRetailPrice = "&" + "lastRetailPrice=" + "true";


    private List<RetailPrice> newlyCreatedPrices;

    private List<WholesalePrice> newlyCreatedWholesalePrices;

    private RetailPrice retailPrice = buildRetailPrice();

    private RetailPrice retailPriceWhenValidToMatchesToday = buildRetailPriceWhenValidToMatchesToday();

    private RetailPrice retailPriceCondTypeZmsp = buildRetailPriceWithConditionTypeZmsp();

    private WholesalePrice wholeSalePrice = buildWholeSalePrice();

    private RetailPrice storePrice = buildStorePrice();

    private RetailPrice storePriceWithEmptyPriceInfoList = buildStorePriceWithEmptyPriceInfoList();

    private RetailPrice emptyPriceAtStoreAndValidPriceAtPriceList = buildEmptyStorePriceAndPriceAtPriceList();

    private GlnToSapSiteCodeCache glnToSapSiteCodeCache = buildGlnToSapSiteCodeCache();

    private final String PRODUCT_ID = "214234234";

    private final String PRODUCT_ID_1 = "123400";

    private final String PRODUCT_ID_2 = "000000000060513926";

    private final String PRODUCT_ID_WITH_EMPTY_STORE_PRICE = "000000000060513927";

    static final String CURRENT_PRICE_PRODUCT_ID = "000000000060513928";

    private final String PRODUCT_ID_WITH_PRICE_AT_PRICELIST = "000000000060513929";

    private final String TEST_NODE_ID = "7777777777777";

    private final String TEST_NODE_ID_FOR_CURRENT_PRICE = "1300";

    private final String TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS = "5012068004376";

    private final String PRODUCT_ID_ZMSP = "987456321";

    private final String TEST_SAP_SITE_CODE = "7777";

    private final String minPriceNodeId = "A9";

    private final String getCurrentPrice = "contract/raml/responses/get-current-price-200.schema.json";

    private final String postCurrentPrice = "contract/raml/responses/post-current-price-200.schema.json";

    private final String getPrice = "contract/raml/responses/get-price-200.schema.json";

    private final String get404Price = "contract/raml/responses/get-current-price-404.schema.json";

    private final String SLASH = "/";

    private final String NODE_ID = Constant.whiteListPriceLists[0];

    private static final String MESSAGE = "message";

    private static final String MESSAGE_PRICE_NOT_FOUND = "Price for product with id 000000000060513927 was not found for date 2017-04-08";

    private RetailPrice retailPriceWithCurrentDate = buildRetailPriceWithCurrentDate();

    private RetailPrice buildRetailPrice() {
        return PriceFactory.getPrice();
    }

    private RetailPrice buildRetailPriceWithCurrentDate() {
        RetailPrice retailPriceVal = PriceFactory.getStorePrice(PRODUCT_ID_2, TEST_NODE_ID);
        retailPriceVal.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().get(1).setValidTo(Instant.ofEpochMilli(253398437395000L).atZone(ZoneId.systemDefault()).toLocalDate());
        return  retailPriceVal;
    }

    private RetailPrice buildRetailPriceWhenValidToMatchesToday() {
        return PriceFactory.getPriceWhenValidToMatchesToday();
    }

    private RetailPrice buildRetailPriceWithConditionTypeZmsp() {
        return PriceFactory.getPriceWithConditionTypeZmsp(PRODUCT_ID_ZMSP);
    }

    private WholesalePrice buildWholeSalePrice() {
        return PriceFactory.getWholesalePrice();
    }

    private RetailPrice buildStorePrice() {
        return PriceFactory.getStorePrice(PRODUCT_ID, TEST_NODE_ID);
    }

    private RetailPrice buildStorePriceWithEmptyPriceInfoList() {
        return PriceFactory.getStorePriceWithEmptyPriceInfoList(PRODUCT_ID_WITH_EMPTY_STORE_PRICE, TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS);
    }

    private RetailPrice buildEmptyStorePriceAndPriceAtPriceList() {
        return PriceFactory.getEmptyStorePriceAndPriceAtPriceList(PRODUCT_ID_WITH_PRICE_AT_PRICELIST, TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS);
    }

    private GlnToSapSiteCodeCache buildGlnToSapSiteCodeCache() {
        return PriceFactory.getGlnToSapSiteCodeCache(TEST_NODE_ID, TEST_SAP_SITE_CODE);
    }

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String BODY_POST_CURRENT_RETAIL_PRICE = "{\"productIds\": [ \"214234234\" ]}";

    private static final String BODY_POST_EMPTY_STORE_PRICE = "{\"productIds\": [ \"000000000060513927\" ]}";

    private static final String BODY_POST_EMPTY_STORE_PRICE_WITH_PRICELIST_PRICE = "{\"productIds\": [ \"000000000060513929\" ]}";


    private static final String TEST_LEVEL = "STORE";




    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        path = "http://localhost:" + port + "/api/prices/";
        newlyCreatedPrices = new ArrayList<>();
        newlyCreatedWholesalePrices = new ArrayList<>();
        initialData = (int) priceRepository.count();
        priceRepository.save(retailPrice);
        priceRepository.save(retailPriceWithCurrentDate);
        newlyCreatedPrices.add(retailPriceWithCurrentDate);
        newlyCreatedPrices.add(retailPrice);
        priceRepository.save(storePrice);
        newlyCreatedPrices.add(storePrice);
        priceRepository.save(retailPriceCondTypeZmsp);
        newlyCreatedPrices.add(retailPriceCondTypeZmsp);
        priceRepository.save(retailPriceWhenValidToMatchesToday);
        newlyCreatedPrices.add(storePriceWithEmptyPriceInfoList);
        priceRepository.save(storePriceWithEmptyPriceInfoList);
        newlyCreatedPrices.add(emptyPriceAtStoreAndValidPriceAtPriceList);
        priceRepository.save(emptyPriceAtStoreAndValidPriceAtPriceList);
        wholesalePriceRepository.save(wholeSalePrice);
        newlyCreatedWholesalePrices.add(wholeSalePrice);

        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
        cacheLoader.refreshSapSiteCodeToGlnCache();
    }

    @AfterEach
    public void tearDown() {
        if (newlyCreatedPrices != null && newlyCreatedPrices.size() > 0) {
            priceRepository.deleteAll(newlyCreatedPrices);
            wholesalePriceRepository.delete(wholeSalePrice);
            glnToSapSiteCodeCacheRepository.deleteById(glnToSapSiteCodeCache.getId());
            cacheLoader.refreshSapSiteCodeToGlnCache();
        }
    }



    @Test
    public void getsPriceById() {
        given().config(relaxedValidationConfig).get(path + V1 + retailPrice.getProductId())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getPrice));
    }

    @Test
    public void getsPriceByIdWhenEmptyStorePriceInfosExist() {
        given().config(relaxedValidationConfig).get(path + V1 + PRODUCT_ID_WITH_PRICE_AT_PRICELIST)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getPrice));
    }

    @Test
    public void getsPriceByIdWhenOnlyEmptyStorePricesExist() {
        given().config(relaxedValidationConfig).get(path + V1 + PRODUCT_ID_WITH_EMPTY_STORE_PRICE)
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(get404Price));
    }

    @Test
    public void getMinPriceForConditionTypeZmsp() {
        given().config(relaxedValidationConfig).get(path + V1 + "minPrice/" + retailPriceCondTypeZmsp.getProductId() + "/PRICELIST/" + minPriceNodeId)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getPrice));
    }

    @Test
    public void getCurrentPrice() {
        given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + PRODUCT_ID + SLASH + TEST_NODE_ID + currentPriceDate)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getCurrentPrice));
    }

    @Test
    public void getCurrentPriceWithoutDate() {
        given().config(relaxedValidationConfig).get(path + V1 + currentServiceWithoutDateUri + PRODUCT_ID_2 + nodeValue + TEST_NODE_ID + currentPrice)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getCurrentPrice));
    }

    @Test
    public void getCurrentPriceWhenPriceInfoListIsEmpty() {
        given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + PRODUCT_ID_WITH_EMPTY_STORE_PRICE + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate)
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(get404Price))
                .body(MESSAGE, containsString(MESSAGE_PRICE_NOT_FOUND));
    }

    @Test
    public void getLastRetailPriceWhenPriceInfoListIsEmpty() {
        given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + PRODUCT_ID_WITH_EMPTY_STORE_PRICE + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate + lastRetailPrice)
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(get404Price))
                .body(MESSAGE, containsString(MESSAGE_PRICE_NOT_FOUND));
    }


    @Test
    public void getCurrentPriceWhenNoStorePriceButPriceUpTheLevel() {
        given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + PRODUCT_ID_WITH_PRICE_AT_PRICELIST + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getCurrentPrice));
    }

    @Test
    public void getLastRetailPriceWhenNoStorePriceButPriceUpTheLevel() {
        given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + PRODUCT_ID_WITH_PRICE_AT_PRICELIST + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate + lastRetailPrice)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getCurrentPrice));
    }


    @Test
    public void getCurrentPriceWhenValidToMatchesToday() {
        given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + CURRENT_PRICE_PRODUCT_ID + SLASH + TEST_NODE_ID_FOR_CURRENT_PRICE)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getCurrentPrice));
    }

    @Test
    public void postCurrentPrice() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_CURRENT_RETAIL_PRICE)
                .when()
                .post(path + V1 + currentServiceUri + TEST_LEVEL + SLASH + TEST_NODE_ID + currentPriceDate)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(postCurrentPrice));
    }

    @Test
    public void postCurrentPriceWhenStorePricesAreEmpty() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_EMPTY_STORE_PRICE)
                .when()
                .post(path + V1 + currentServiceUri + TEST_LEVEL + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(postCurrentPrice))
                .body(containsString("[]"));
    }

    @Test
    public void postLastRetailPriceWhenStorePricesAreEmpty() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_EMPTY_STORE_PRICE)
                .when()
                .post(path + V1 + currentServiceUri + TEST_LEVEL + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate + lastRetailPrice)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(postCurrentPrice))
                .body(containsString("[]"));
    }

    @Test
    public void postCurrentPriceWhenNoStorePricesButPricelistPrices() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_EMPTY_STORE_PRICE_WITH_PRICELIST_PRICE)
                .when()
                .post(path + V1 + currentServiceUri + TEST_LEVEL + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(postCurrentPrice));
    }

    @Test
    public void postLastRetailPriceWhenNoStorePricesButPricelistPrices() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_EMPTY_STORE_PRICE_WITH_PRICELIST_PRICE)
                .when()
                .post(path + V1 + currentServiceUri + TEST_LEVEL + SLASH + TEST_NODE_ID_FOR_EMPTY_PRICE_INFOS + currentPriceDate + lastRetailPrice)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(postCurrentPrice));
    }

    @Test
    public void postsLabelTypeById() {
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_LABEL_TYPE_JSON)
                .when()
                .post(path + V1 + PATH_POST_LABEL_TYPE + retailPrice.getProductId())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_SUCCESS_JSON));
    }

    // wholesale price test case

    @Test
    public void getWholeSalePrice() {
        wholeSalePrice.getPriceHierarchies().get(0).setNodeId(Constant.whiteListPriceLists[0]);
        wholesalePriceRepository.save(wholeSalePrice);

        given().config(relaxedValidationConfig).get(path + V1 + wholesalePriceUri + wholeSalePrice.getProductId() + SLASH + wholeSalePrice.getPriceHierarchies().get(0).getLevel() + SLASH + wholeSalePrice.getPriceHierarchies().get(0).getNodeId())

                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(getPrice));
    }

    @Test
    public void validateNodeIdForStorePrice() {
        Response response = given()
                .config(relaxedValidationConfig)
                .get(path + V1 + PRODUCT_ID);
        JsonPath jsonPathEvaluator = response.jsonPath();
        String nodeId = jsonPathEvaluator.get("priceHierarchies[0].nodeId");
        Assertions.assertTrue(nodeId.length() == 13);

    }

    @Test
    public void postWholesalePrices() {
        wholeSalePrice.getPriceHierarchies().get(0).setNodeId(NODE_ID);
        wholesalePriceRepository.save(wholeSalePrice);
        final String BODY_POST_WHOLESALE_PRICE = "{\"productIds\": [ \"" + PRODUCT_ID_1 + "\" ]}";
        given()
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_WHOLESALE_PRICE)
                .when()
                .post(path + V1 + wholesalePriceUri + "PRICELIST/" + NODE_ID)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/post-wholesale-prices.schema.json"));
    }

}



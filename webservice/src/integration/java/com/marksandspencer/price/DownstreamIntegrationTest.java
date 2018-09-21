

package com.marksandspencer.price;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.UserConfig;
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
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;



/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class DownstreamIntegrationTest {

	public static final String V1 = "v1/";

	@Autowired
	private PriceRepository priceRepository;

    @Autowired
    private WholesalePriceRepository wholesalePriceRepository;

	@Autowired
	private PriceConfig priceConfig;

	@Autowired
	private UserConfig userConfig;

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

	private static final int PAGE_MAX_SIZE = 99;

	private int initialData;

	private String currentServiceUri = "currentRetailPrice/";

    private String wholesalePriceUri = "wholesalePrice/";

    private String currentPriceDate = "?" + "date=" + "2017-04-08";

	private List<RetailPrice> newlyCreatedPrices;

    private List<WholesalePrice> newlyCreatedWholesalePrices;

	private RetailPrice retailPrice = buildRetailPrice();

    private WholesalePrice wholeSalePrice = buildWholeSalePrice();

	private RetailPrice storePrice = buildStorePrice();

	private GlnToSapSiteCodeCache glnToSapSiteCodeCache = buildGlnToSapSiteCodeCache();

	private final String PRODUCT_ID = "214234234";

    private final String TEST_NODE_ID = "7777777777777";

	private final String TEST_SAP_SITE_CODE = "7777";

	private RetailPrice buildRetailPrice() {
		return PriceFactory.getPrice();
	}

    private WholesalePrice buildWholeSalePrice() {
        return PriceFactory.getWholesalePrice();
    }


    private RetailPrice buildStorePrice() {
		return PriceFactory.getStorePrice(PRODUCT_ID, TEST_SAP_SITE_CODE);
	}

	private GlnToSapSiteCodeCache buildGlnToSapSiteCodeCache() {
		return PriceFactory.getGlnToSapSiteCodeCache(TEST_NODE_ID, TEST_SAP_SITE_CODE);
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		path = priceConfig.getEndpoint() + ":" + port + "/api/prices/";
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		newlyCreatedPrices = new ArrayList<>();
        newlyCreatedWholesalePrices = new ArrayList<>();

		initialData = (int) priceRepository.count();
		priceRepository.save(retailPrice);
        newlyCreatedPrices.add(retailPrice);
		priceRepository.save(storePrice);
		newlyCreatedPrices.add(storePrice);

        wholesalePriceRepository.save(wholeSalePrice);
        newlyCreatedWholesalePrices.add(wholeSalePrice);

        glnToSapSiteCodeCacheRepository.save(glnToSapSiteCodeCache);
        cacheLoader.refreshSapSiteCodeToGlnCache();
	}

	@After
	public void tearDown() {
		if (newlyCreatedPrices != null && newlyCreatedPrices.size() > 0) {
			priceRepository.delete(newlyCreatedPrices);
            wholesalePriceRepository.delete(wholeSalePrice);
			glnToSapSiteCodeCacheRepository.delete(glnToSapSiteCodeCache.getId());
			cacheLoader.refreshSapSiteCodeToGlnCache();
		}
	}

	@Test
	public void getsPriceById() {
		given().config(relaxedValidationConfig).get(path + V1 + retailPrice.getProductId())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json"));
	}

	@Test
	public void getCurrentPrice() {
		given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + PRODUCT_ID + "/" + TEST_NODE_ID + currentPriceDate)
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-current-price-200.schema.json"));
	}

	@Ignore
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

		given().config(relaxedValidationConfig).get(path + V1 + wholesalePriceUri + wholeSalePrice.getProductId() + "/" + wholeSalePrice.getPriceHierarchies().get(0).getLevel() + "/" + wholeSalePrice.getPriceHierarchies().get(0).getNodeId())

				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json"));
	}

}


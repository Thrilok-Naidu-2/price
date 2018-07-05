

package com.marksandspencer.price;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.junit.After;
import org.junit.Before;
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
import static org.hamcrest.core.IsEqual.equalTo;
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

	private RetailPrice testService = buildTestService();

    private WholesalePrice testWholesaleService = buildTestWholesaleService();

	private RetailPrice testStoreService = buildStoreTestService();

	private final String PRODUCT_ID = "214234234";

    private final String NODE_ID = "5012068020222";

	private final String SAP_SITE_CODE_FOR_5012068020222 = "2022";

	private RetailPrice buildTestService() {
		return PriceFactory.getPrice();
	}

    private WholesalePrice buildTestWholesaleService() {
        return PriceFactory.getWholesalePrice();
    }


    private RetailPrice buildStoreTestService() {
		return PriceFactory.getStorePrice(PRODUCT_ID, SAP_SITE_CODE_FOR_5012068020222);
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
		priceRepository.save(testService);
        newlyCreatedPrices.add(testService);
		priceRepository.save(testStoreService);
		newlyCreatedPrices.add(testStoreService);

        wholesalePriceRepository.save(testWholesaleService);
        newlyCreatedWholesalePrices.add(testWholesaleService);
	}

	@After
	public void tearDown() {
		if (newlyCreatedPrices != null && newlyCreatedPrices.size() > 0) {
			priceRepository.delete(newlyCreatedPrices);
            wholesalePriceRepository.delete(testWholesaleService);
		}
	}
	
	@Test
	public void getsPrices() {
		final int priceListSize = Math.min(PAGE_MAX_SIZE, initialData + newlyCreatedPrices.size());

		given().config(relaxedValidationConfig).get(path + V1 + "listing?page=0&size=99")
				.then()
				.statusCode(200)
				.body("prices.listing.content.size()", equalTo(priceListSize));
	}

	@Test
	public void getsPriceById() {
		given().config(relaxedValidationConfig).get(path + V1 + testService.getProductId())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json"));
	}

	/*@Test
	public void getCurrentPrice() {
		given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + PRODUCT_ID + "/" + NODE_ID + currentPriceDate)
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-current-price-200.schema.json"));
	}*/

	@Test
	public void postsLabelTypeById() {
		given()
				.config(relaxedValidationConfig)
				.contentType(ContentType.JSON)
				.body(BODY_POST_LABEL_TYPE_JSON)
		.when()
				.post(path + V1 + PATH_POST_LABEL_TYPE + testService.getProductId())
		.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_SUCCESS_JSON));
	}

	// wholesale price test case

    @Test
	public void getWholeSalePrice() {
		testWholesaleService.getPriceHierarchies().get(0).setNodeId(Constant.whiteListPriceLists[0]);
		wholesalePriceRepository.save(testWholesaleService);

		given().config(relaxedValidationConfig).get(path + V1 + wholesalePriceUri + testWholesaleService.getProductId() + "/" + testWholesaleService.getPriceHierarchies().get(0).getLevel() + "/" + testWholesaleService.getPriceHierarchies().get(0).getNodeId())

				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json"));
	}

}


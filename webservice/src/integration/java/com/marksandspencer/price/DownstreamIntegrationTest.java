

package com.marksandspencer.price;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.domain.event.AdminPriceLabelUpdateEvent;
import com.marksandspencer.price.domain.event.EventType;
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
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.util.Arrays.asList;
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
	private PriceConfig priceConfig;

	@Autowired
	private CacheLoader cacheLoader;

	@Autowired
	private GlnToSapSiteCodeCacheRepository glnToSapSiteCodeCacheRepository;

	@LocalServerPort
	private int port;

	@Autowired
	public static EmbeddedKafkaBroker embeddedKafkaBroker = new EmbeddedKafkaBroker(1, false);

	private static KafkaProducer kafkaProducer;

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

	private RetailPrice retailPriceWhenValidToMatchesToday = buildRetailPriceWhenValidToMatchesToday();

	private RetailPrice retailPriceCondTypeZmsp = buildRetailPriceWithConditionTypeZmsp();

    private WholesalePrice wholeSalePrice = buildWholeSalePrice();

	private RetailPrice storePrice = buildStorePrice();

	private GlnToSapSiteCodeCache glnToSapSiteCodeCache = buildGlnToSapSiteCodeCache();

	private final String PRODUCT_ID = "214234234";

	static final String CURRENT_PRICE_PRODUCT_ID = "000000000060513928";

    private final String TEST_NODE_ID = "7777777777777";

	private final String TEST_NODE_ID_FOR_CURRENT_PRICE = "1300";

    private final String PRODUCT_ID_ZMSP = "987456321";

	private final String TEST_SAP_SITE_CODE = "7777";

	private final String minPriceNodeId = "A9";

	private final String PRODUCT_ID_1 = "123400";

	private final String NODE_ID = Constant.whiteListPriceLists[0];

	private RetailPrice buildRetailPrice() {
		return PriceFactory.getPrice();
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

	private GlnToSapSiteCodeCache buildGlnToSapSiteCodeCache() {
		return PriceFactory.getGlnToSapSiteCodeCache(TEST_NODE_ID, TEST_SAP_SITE_CODE);
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	private static final String EVENT_URL = "/api/prices/v1/admin/labelType";

	private static final String BODY_POST_CURRENT_RETAIL_PRICE = "{\"productIds\": [ \"214234234\" ]}";

	private static final String TEST_LEVEL = "STORE";


	@BeforeAll
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafkaBroker.getBrokersAsString());
		Map<String, Object> props = new HashMap<>();
		props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
				embeddedKafkaBroker.getBrokersAsString());
		props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
				StringSerializer.class);
		props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
				JsonSerializer.class);
		props.put(ProducerConfig.ACKS_CONFIG, "all");

		kafkaProducer = new KafkaProducer<>(props);
	}

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@BeforeEach
	public void setup() {
		path = priceConfig.getEndpoint() + ":" + port + "/api/prices/";
		newlyCreatedPrices = new ArrayList<>();
        newlyCreatedWholesalePrices = new ArrayList<>();
		initialData = (int) priceRepository.count();
		priceRepository.save(retailPrice);
        newlyCreatedPrices.add(retailPrice);
		priceRepository.save(storePrice);
		newlyCreatedPrices.add(storePrice);
		priceRepository.save(retailPriceCondTypeZmsp);
		newlyCreatedPrices.add(retailPriceCondTypeZmsp);
		priceRepository.save(retailPriceWhenValidToMatchesToday);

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

	private AdminPriceLabelUpdateEvent buildAdminPriceLabelUpdateEvent() {
		AdminPriceLabelUpdateEvent adminPriceLabelUpdateEvent = new AdminPriceLabelUpdateEvent();
		adminPriceLabelUpdateEvent.setEventId("id1");
		adminPriceLabelUpdateEvent.setEventTime(Instant.now());
		adminPriceLabelUpdateEvent.setEventType(EventType.UPDATE.toString());
		adminPriceLabelUpdateEvent.setEventMessages(asList(new AdminPriceLabelUpdateEvent.EventMessage("1234", "J")));
		adminPriceLabelUpdateEvent.setEventUrl(EVENT_URL);
		return adminPriceLabelUpdateEvent;
	}

	@Disabled
	@Test
	public void getsPriceById() {
		given().config(relaxedValidationConfig).get(path + V1 + retailPrice.getProductId())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json"));
	}

	@Test
	public void getMinPriceForConditionTypeZmsp() {
		given().config(relaxedValidationConfig).get(path + V1 + "minPrice/" + retailPriceCondTypeZmsp.getProductId() + "/PRICELIST/" + minPriceNodeId)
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

	@Test
	public void getCurrentPriceWhenValidToMatchesToday() {
		given().config(relaxedValidationConfig).get(path + V1 + currentServiceUri + CURRENT_PRICE_PRODUCT_ID + "/" + TEST_NODE_ID_FOR_CURRENT_PRICE)
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-current-price-200.schema.json"));
	}

	@Test
	public void postCurrentPrice() {
		given()
				.config(relaxedValidationConfig)
				.contentType(ContentType.JSON)
				.body(BODY_POST_CURRENT_RETAIL_PRICE)
				.when()
				.post(path + V1 + currentServiceUri + TEST_LEVEL + "/" + TEST_NODE_ID + currentPriceDate)
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/post-current-price-200.schema.json"));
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

		given().config(relaxedValidationConfig).get(path + V1 + wholesalePriceUri + wholeSalePrice.getProductId() + "/" + wholeSalePrice.getPriceHierarchies().get(0).getLevel() + "/" + wholeSalePrice.getPriceHierarchies().get(0).getNodeId())

				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json"));
	}

	@Disabled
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


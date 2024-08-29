
package com.marksandspencer.price;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
public class WholeSalePriceAcceptanceTest {

    @LocalServerPort
    private int port;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    private final String baseUrl = "http://localhost:";

    private final String priceServiceUri = "/api/prices/v1/";

    private final String wholesaleServiceUri = "wholesalePrice/";

    private String wholeSalePricePath = "";

    private String wholeSalePricePath1 = "";

    private String path0 =  "get(0).productId";

    private String path1 = "get(1).productId";

    @MockBean(name = "wholesalePriceService")
    private WholesalePriceService mockWholesalePriceService;

    @MockBean(name = "priceService")
    private PriceService mockPriceService;

    private final String productId = "123400";

    private final String nodeId = "2002";

    private static final String INVALID_PRODUCT_ID = "00000000006017487";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String MESSAGE = "message";

    private static final String LEVEL = "PRICELIST";

    private static final String ERROR_MESSAGE = "test error message that should be output in response body";

    private static final String SLASH = "/";

    private static final String PRODUCT_1 = "000000022492447002";

    private static final String PRODUCT_2 = "000000000060059727";

    private final List<String> productIds = Collections.unmodifiableList(Arrays.asList(PRODUCT_1, PRODUCT_2));

    private static final String POST_PRODUCT_IDS = "{ \"productIds\": [\"" + PRODUCT_1 + "\", \"" + PRODUCT_2 + "\"]}";

    private static LocalDate START_DATE = LocalDate.parse("2016-08-07");

    private static final LocalDate END_DATE = LocalDate.parse("2017-08-07");

    private static final String PARAMETER_START_DATE = "startDate";

    private static final String PARAMETER_END_DATE = "endDate";

    private static final String BODY_POST_INVALID_PRODUCTID_JSON = "{\"labelType\": \"X\"}";

    private static final String MESSAGE_STR = "message";

    private static final String ERROR_MSG_MALFORMEDJSON = "[$: required property 'productIds' not found]";

    private static final String INFO_REFERENCE = "Info Reference:";



    /**
     * Pre-test method to prepare the database for the tests.
     */

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }


    @BeforeEach
    public void setup() {
        wholeSalePricePath = baseUrl + port + priceServiceUri + wholesaleServiceUri + productId + SLASH + LEVEL + SLASH + nodeId;
        when(mockPriceService.isValidNodeId(anyString(), any(PriceEnums.Level.class), anyString())).thenReturn(true);
    }

    @Test
    public void shouldGetWholesalePrice() {
        when(mockWholesalePriceService.getWholesalePrice(productId, PriceEnums.Level.PRICELIST, nodeId, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getWholesalePrice()));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(wholeSalePricePath).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
        verify(mockWholesalePriceService, times(1)).getWholesalePrice(productId, PriceEnums.Level.PRICELIST, nodeId, null, null);
    }

    @Test
    public void shouldThrowNoPriceFoundExceptionForWholesale() {
        wholeSalePricePath1 = baseUrl + port + priceServiceUri + wholesaleServiceUri + INVALID_PRODUCT_ID + SLASH + LEVEL + SLASH + nodeId;
        when(mockWholesalePriceService.getWholesalePrice(INVALID_PRODUCT_ID, PriceEnums.Level.PRICELIST, nodeId, null, null)).thenThrow(new NoPriceFoundException(ERROR_MESSAGE));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(wholeSalePricePath1).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_NOT_FOUND)
                .body(MESSAGE, containsString(ERROR_MESSAGE));
        verify(mockWholesalePriceService, times(1)).getWholesalePrice(INVALID_PRODUCT_ID, PriceEnums.Level.PRICELIST, nodeId, null, null);
    }

    @Test
    public void shouldGetWholesalePrices() {
        final String path = baseUrl + port + priceServiceUri + wholesaleServiceUri + LEVEL + SLASH + nodeId;
        when(mockWholesalePriceService.getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, null, null))
                .thenReturn(PriceFactory.getWholesalePrices());
        given().config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .post(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_OK)
                .body(path0, equalTo(PRODUCT_1))
                .body(path1, equalTo(PRODUCT_2));
        verify(mockWholesalePriceService, times(1)).getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, null, null);
    }

    @Test
    public void shouldGetWholesalePricesByStartDateAndEndDate() {
        final String path = baseUrl + port + priceServiceUri + wholesaleServiceUri + LEVEL + SLASH + nodeId + "?startDate=" + START_DATE + "&endDate=" + END_DATE;
        when(mockWholesalePriceService.getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, START_DATE, END_DATE))
                .thenReturn(PriceFactory.getWholesalePrices());
        given().config(relaxedValidationConfig)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .queryParam(PARAMETER_END_DATE, END_DATE.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .post(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_OK)
                .body(path0, equalTo(PRODUCT_1))
                .body(path1, equalTo(PRODUCT_2));
        verify(mockWholesalePriceService, times(1)).getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, START_DATE, END_DATE);
    }

    @Test
    public void shouldGetWholesalePricesByStartDate() {
        final String path = baseUrl + port + priceServiceUri + wholesaleServiceUri + LEVEL + SLASH + nodeId + "?startDate=" + START_DATE;
        when(mockWholesalePriceService.getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, START_DATE, null))
                .thenReturn(PriceFactory.getWholesalePrices());
        given().config(relaxedValidationConfig)
                .queryParam(PARAMETER_START_DATE, START_DATE.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .post(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_OK)
                .body(path0, equalTo(PRODUCT_1))
                .body(path1, equalTo(PRODUCT_2));
        verify(mockWholesalePriceService, times(1)).getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, START_DATE, null);
    }

    @Test
    public void shouldGetWholesalePricesByEndDate() {
        final String path = baseUrl + port + priceServiceUri + wholesaleServiceUri + LEVEL + SLASH + nodeId + "?endDate=" + END_DATE;
        when(mockWholesalePriceService.getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, null, END_DATE))
                .thenReturn(PriceFactory.getWholesalePrices());
        given().config(relaxedValidationConfig)
                .queryParam(PARAMETER_END_DATE, END_DATE.toString())
                .contentType(ContentType.JSON)
                .body(POST_PRODUCT_IDS)
                .post(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_OK)
                .body(path0, equalTo(PRODUCT_1))
                .body(path1, equalTo(PRODUCT_2));
        verify(mockWholesalePriceService, times(1)).getWholesalePrices(productIds, PriceEnums.Level.PRICELIST, nodeId, null, END_DATE);
    }

    @Test
    public void shouldThrowValidationExceptionForInvalidJsonFields() {

        final String pathVal = baseUrl + port + priceServiceUri + "wholesalePrice" + SLASH + LEVEL + SLASH + nodeId;
        given().config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(BODY_POST_INVALID_PRODUCTID_JSON)
                .post(pathVal)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE_STR, containsString(ERROR_MSG_MALFORMEDJSON))
                .and()
                .body(MESSAGE_STR, containsString(INFO_REFERENCE));
    }
}



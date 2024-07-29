package com.marksandspencer.price;

import com.marksandspencer.price.exception.ConversionFailedException;
import com.marksandspencer.price.exception.DateFormatException;
import com.marksandspencer.price.exception.PriceWebserviceException;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.FuturePriceListingByStartDate;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.service.AdminPriceService;
import com.marksandspencer.price.service.PriceService;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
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
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
public class AcceptanceTest {

    private static final String NODEID = "21";

    @LocalServerPort
    private int port;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    private final String baseUrl = "http://localhost:";

    private final String priceServiceUri = "/api/prices/v1/";

    private String path = "";

    private static final String SLASH_SYMB = "/";

    private String currentServiceUri = "currentRetailPrice/";

    private String currentServiceWithoutDateUri = "retail-prices/products/";

    private String currentPrice = "/current-price";

    private String nodesValue = "/nodes/";

    private String currentPricePath = "";

    private String currentPricePathWithoutDate = "";

    private String priceListPath = "";

    @MockBean(name = "priceService")
    private PriceService mockPriceService;

    @MockBean(name = "adminPriceService")
    private AdminPriceService mockAdminPriceService;

    private final String PRODUCTID = "productId";

    private final String product_Idval = "123400";

    private final String nodeIdVal = "2002";

    private final String NODEID_21 = "/21";

    private final String NODEID_01 = "01";

    private final String NODEID_STORE = "5012068021434";

    private final String minPriceNodeId = "A9";

    private final String RET_PRICE_PATH = "retailPrice/";

    private final LocalDate today = LocalDate.now();

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String BODY_POST_INVALID_LABEL_TYPE_JSON = "{\"labelType\": \"X\"}";

    private static final String BODY_POST_INVALID_PRODUCTID_JSON = "{\"labelType\": \"X\"}";

    private static final String BODY_POST_MALFORMED_PRODUCTID_JSON = "{\"labelType\": }\"X\"}";

    private static final String ERROR_MSG_MALFORMEDJSON = "error: object has missing required properties ([\"productIds\"])";

    private static final String ERROR_MSG_INVALIDJSON = "JSON parse error: Unexpected character ('}' (code 125))";

    private static final String MESSAGE_STR = "message";

    private static final String LEVEL_STR = "PRICELIST";

    private static final String LEVEL_STORE = "STORE";

    private static final String INFO_REFERENCE = "Info Reference:";

    private static final String PRICELIST_URI = "priceListByStartDate/";

    private static final String ERROR_MSG = "test error message that should be output in response body";

    private static final String HIDDEN_ERROR_MSG = "test error message that should not be output in response body";

    private static final LocalDate VALIDTODATE = LocalDate.parse("2017-08-07");

    private static final LocalDate VALIDFROMDATE = LocalDate.parse("2016-08-07");

    private static final PageImpl<PriceListingByStartDate> priceList = PriceFactory.getPriceListByValidFromDate();

    private static final PageImpl<FuturePriceListingByStartDate> futurePriceList = PriceFactory.getFuturePriceByStartDate();

    static final String DEFAULT_PRICE_ID = "123400";

    /**
     * Pre-test method to prepare the database for the tests.
     */

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }


    @BeforeEach
    public void setup() {
        path = baseUrl + port + priceServiceUri + product_Idval;
        currentPricePath = baseUrl + port + priceServiceUri + currentServiceUri + product_Idval + SLASH_SYMB + nodeIdVal;
        priceListPath = baseUrl + port + priceServiceUri + PRICELIST_URI + LEVEL_STR  + NODEID_21 + "?startDate=" + VALIDFROMDATE + "&endDate=" + VALIDTODATE + "&page=1&size=2";
        currentPricePathWithoutDate = baseUrl + port + priceServiceUri + currentServiceWithoutDateUri + product_Idval + nodesValue + nodeIdVal + currentPrice;
        when(mockPriceService.isValidNodeId(anyString(), any(PriceEnums.Level.class), anyString())).thenReturn(true);
    }

    @Test
    public void shouldGetPrice() {
        when(mockPriceService.getPrice(product_Idval)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPrice()));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    public void shouldGetPromotionalPrice() {
        when(mockPriceService.getPrice(product_Idval)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPromotionalPrice()));

        given().config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_OK)
                .body(PRODUCTID, equalTo(product_Idval))
                .body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].promotion", equalTo("0500033780"));
        verify(mockPriceService, times(1)).getPrice(anyString());    }

    @Test
    public void shouldGetAverageAmount() {
        when(mockPriceService.getPrice(product_Idval)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPromotionalPrice()));

        given().config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .contentType(ContentType.JSON)
                .statusCode(HttpStatus.SC_OK)
                .body("productId", equalTo(product_Idval))
                .body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].averageAmount", equalTo("120.3"));
        verify(mockPriceService, times(1)).getPrice(anyString());    }

    @Test
    public void shouldThrowExceptionIfOrganisationPriceNotFound() {
        when(mockPriceService.getCurrentPrice(product_Idval, PriceEnums.Level.STORE, nodeIdVal, today)).thenThrow(new NoPriceFoundException(ERROR_MSG));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(currentPricePath).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_NOT_FOUND)
                .body(MESSAGE_STR, containsString(ERROR_MSG))
                .and().body(MESSAGE_STR, containsString(INFO_REFERENCE));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    public void shouldGetCurrentPriceAtOrganisationLevel() {
        when(mockPriceService.getCurrentPrice(product_Idval, PriceEnums.Level.STORE, nodeIdVal, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getOrganisationPrice(product_Idval), today));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(currentPricePath).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    public void shouldGetPriceForZmspConditionType() {
        final String pathVal = baseUrl + port + priceServiceUri + "minPrice/" + product_Idval + SLASH_SYMB + LEVEL_STR + SLASH_SYMB + minPriceNodeId;
        when(mockPriceService.getPrice(product_Idval, PriceEnums.Level.PRICELIST, minPriceNodeId, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceWithConditionTypeZmsp(product_Idval)));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }

    @Test
    public void shouldGetCurrentPrice() {
        when(mockPriceService.getCurrentPrice(product_Idval, PriceEnums.Level.STORE, nodeIdVal, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getStorePrice(DEFAULT_PRICE_ID, nodeIdVal), today));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(currentPricePath).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    public void shouldGetCurrentPriceWithoutDate() {
        when(mockPriceService.getCurrentPrice(product_Idval, PriceEnums.Level.STORE, nodeIdVal, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getStorePrice(DEFAULT_PRICE_ID, nodeIdVal), today));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(currentPricePathWithoutDate).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    public void shouldGetCurrentPriceWithTprDetails() {
        when(mockPriceService.getCurrentPrice(product_Idval, PriceEnums.Level.STORE, nodeIdVal, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getBasicTprPrice(DEFAULT_PRICE_ID, nodeIdVal), today));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(currentPricePath).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval)).body("tprType", equalTo("0004"));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    public void shouldGetPriceForPriceListWithTprDetails() {
        final String pathVal = baseUrl + port + priceServiceUri + RET_PRICE_PATH + product_Idval + SLASH_SYMB + LEVEL_STR + SLASH_SYMB + NODEID_01;
        when(mockPriceService.getPrice(product_Idval, PriceEnums.Level.PRICELIST, NODEID_01, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceListTprPrice(product_Idval)));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval))
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json")).body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].tprType", equalTo("0004"));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }

    @Test
    public void shouldGetStorePriceForPriceListWithTprDetails() {
        final String pathVal = baseUrl + port + priceServiceUri + RET_PRICE_PATH + product_Idval + SLASH_SYMB + LEVEL_STORE + SLASH_SYMB + NODEID_STORE;
        when(mockPriceService.getPrice(product_Idval, PriceEnums.Level.STORE, NODEID_STORE, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceListTprPrice(product_Idval)));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval))
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json")).body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].tprType", equalTo("0004"));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }

    @Test
    public void shouldThrowDateFormatException() {
        when(mockPriceService.getPrice(product_Idval)).thenThrow(new DateFormatException(ERROR_MSG));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE_STR, containsString(ERROR_MSG))
                .and().body(MESSAGE_STR, containsString(INFO_REFERENCE));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    public void shouldThrowNoPriceFoundException() {
        when(mockPriceService.getPrice(product_Idval)).thenThrow(new NoPriceFoundException(ERROR_MSG));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_NOT_FOUND)
                .body(MESSAGE_STR, containsString(ERROR_MSG));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    public void shouldThrowConversionFailedException() {
        when(mockPriceService.getPrice(product_Idval)).thenThrow(new ConversionFailedException(ERROR_MSG));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE_STR, containsString(ERROR_MSG));
        verify(mockPriceService, times(1)).getPrice(anyString());

    }

    @Test
    public void shouldThrowInternalServerErrorForDbDownException() {
        when(mockPriceService.getPrice(product_Idval)).thenThrow(new MongoException(HIDDEN_ERROR_MSG));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                .body(MESSAGE_STR, not( containsString(ERROR_MSG)));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
        when(mockPriceService.getPrice(product_Idval)).thenThrow(new AsyncRequestTimeoutException());

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
                .body(MESSAGE_STR, not( containsString(HIDDEN_ERROR_MSG)))
                .and().body(MESSAGE_STR, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    public void shouldThrowBadRequestException() {
        final String pathVal = baseUrl + port + priceServiceUri + "admin/labelType/" + product_Idval;
        when(mockAdminPriceService.updateLabelType(anyString(), anyString())).thenThrow(new IllegalArgumentException(ERROR_MSG));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(BODY_POST_INVALID_LABEL_TYPE_JSON)
                .post(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE_STR, containsString(ERROR_MSG))
                .and().body(MESSAGE_STR, containsString(INFO_REFERENCE));
        verify(mockAdminPriceService, times(1)).updateLabelType(anyString(), anyString());
    }

    // price listing by validfrom date

    @Test
    public void shouldGetPricelistByValidFromDate() throws PriceWebserviceException {

        PageRequest pageRequest = PageRequest.of(1, 2);

        when(mockPriceService.isValidStartDateRange(VALIDFROMDATE, VALIDTODATE)).thenReturn(true);
        when(mockPriceService.getPricesByStartDate(PriceEnums.Level.PRICELIST, NODEID, VALIDFROMDATE, VALIDTODATE, pageRequest)).thenReturn(priceList);

        int exp = (int) priceList.getTotalElements();

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(priceListPath).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK)
                .body("totalElements", equalTo(exp));

        verify(mockPriceService, times(1)).getPricesByStartDate(PriceEnums.Level.PRICELIST, NODEID, VALIDFROMDATE, VALIDTODATE, pageRequest);

    }

    @Test
    public void shouldGetFuturePriceByStartDate() throws PriceWebserviceException {

        PageRequest pageRequest = PageRequest.of(0, 2);
        LocalDate currentDate = LocalDate.now();
        LocalDate futureFromDate = currentDate.plusDays(1);
        LocalDate futureToDate = currentDate.plusDays(3);

        String futurePriceByStartDateUri = baseUrl + port + priceServiceUri
                + "futurePriceByStartDate/ClothingAndHome/" + LEVEL_STR + NODEID_21
                + "?startDate=" + futureFromDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                + "&endDate=" + futureToDate.format(DateTimeFormatter.ISO_LOCAL_DATE) + "&page=0&size=2";
        when(mockPriceService.isValidNodeId(NODEID, PriceEnums.Level.PRICELIST,
                Constant.RETAIL_PRICE)).thenReturn(true);
        when(mockPriceService.isValidStartDateRangeForFuturePrice(futureFromDate, futureToDate))
                .thenReturn(true);
        when(mockPriceService.getFuturePriceByStartDate(PriceEnums.AssortmentListTypeTarget.ClothingAndHome,
                PriceEnums.Level.PRICELIST, NODEID, futureFromDate, futureToDate, pageRequest))
                .thenReturn(futurePriceList);

        int exp = (int) priceList.getTotalElements();

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(futurePriceByStartDateUri).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK)
                .body("totalElements", equalTo(exp));

        verify(mockPriceService, times(1)).getFuturePriceByStartDate(PriceEnums.AssortmentListTypeTarget.ClothingAndHome, PriceEnums.Level.PRICELIST, NODEID, futureFromDate, futureToDate, pageRequest);

    }

    @Test
    public void shouldGetCurrentPriceWithfoodsLastRetailPriceDetails() {
        when(mockPriceService.getCurrentPrice(product_Idval, PriceEnums.Level.STORE, nodeIdVal, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getFoodsLastRetailPrice(DEFAULT_PRICE_ID, nodeIdVal), today));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(currentPricePath).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval), "foodsLastRetailPrice", equalTo("20"));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    public void shouldGetRetailPriceWithfoodsLastRetailPriceDetails() {
        final String pathVal = baseUrl + port + priceServiceUri + RET_PRICE_PATH + product_Idval + SLASH_SYMB + LEVEL_STR + SLASH_SYMB + NODEID_01;
        when(mockPriceService.getPrice(product_Idval, PriceEnums.Level.PRICELIST, NODEID_01, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceListFoodsLastRetailPrice(product_Idval)));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval))
                .body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].foodsLastRetailPrice", equalTo("20"));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }

    @Test
    public void shouldGetCurrentOrganisationalPriceWithoutDateForAllLevels() {
        final String pathVal = baseUrl + port + priceServiceUri + "retail-prices/products/" + product_Idval + SLASH_SYMB + "levels/" + "ORGANISATION" + SLASH_SYMB + "nodes/" + NODEID_01 + "/current-price";
        when(mockPriceService.getCurrentPrice(product_Idval, PriceEnums.Level.ORGANISATION, NODEID_01, LocalDate.now())).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getPrice(), today));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(product_Idval));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }


    @Test
    public void shouldThrowValidationExceptionForInvalidJsonFields() {

        final String pathVal = baseUrl + port + priceServiceUri + "retailPrice" + SLASH_SYMB + LEVEL_STR + SLASH_SYMB + NODEID_01;
        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(BODY_POST_INVALID_PRODUCTID_JSON)
                .post(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE_STR, containsString(ERROR_MSG_MALFORMEDJSON))
                .and().body(MESSAGE_STR, containsString(INFO_REFERENCE));
    }

    @Test
    public void shouldThrowExceptionForMalformedJson() {
        final String pathVal = baseUrl + port + priceServiceUri + "currentRetailPrice" + SLASH_SYMB  + LEVEL_STR + SLASH_SYMB + NODEID_01;
        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(BODY_POST_MALFORMED_PRODUCTID_JSON)
                .post(pathVal).then().contentType(ContentType.JSON).statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE_STR, containsString(ERROR_MSG_INVALIDJSON))
                .and().body(MESSAGE_STR, containsString(INFO_REFERENCE));
    }

}





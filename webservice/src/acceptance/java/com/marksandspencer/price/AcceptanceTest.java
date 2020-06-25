package com.marksandspencer.price;

import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.mapper.objects.Price;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.service.AdminPriceService;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.utils.raml.RamlValidator;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
@TestPropertySource(properties = { "security.basic.enabled = false" })
@DirtiesContext
@DisplayName("Acceptance Test")
public class AcceptanceTest {

    private static final String NODEID = "21";

    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost:";

    private String priceServiceUri = "/api/prices/v1/";

    private String path = "";

    private static final String slash = "/";

    private String currentServiceUri = "currentRetailPrice/";

    private String currentPricePath = "";

    private String priceListPath = "";

    private String priceListByLastUpdatedDatePath = "";

    @MockBean(name = "priceService")
    private PriceService mockPriceService;

    @MockBean(name = "adminPriceService")
    private AdminPriceService mockAdminPriceService;

    private final String PRODUCTID = "productId";

    private final String productId = "123400";

    private final String nodeId = "2002";

    private final String NODEID_21 = "/21";

    private final String NODEID_01 = "01";

    private final String NODEID_STORE = "5012068021434";

    private final String minPriceNodeId = "A9";

    private final LocalDate today = LocalDate.now();

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String BODY_POST_INVALID_LABEL_TYPE_JSON = "{\"labelType\": \"X\"}";

    private static final String message = "message";

    private static final String level = "PRICELIST";

    private static final String LEVEL_STORE = "STORE";

    private static final String validFromDate = "2016-08-07";

    private static final String priceListUri = "priceListByStartDate/";

    private static final String priceListByLastUpdatedUri = "priceListByLastUpdatedDate";

    private static final String errorMessage = "test error message that should be output in response body";

    private static final String hiddenErrorMessage = "test error message that should not be output in response body";

    private static String expectedNodeId = "21";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = { "schema.json" };

    private static final LocalDate VALIDTODATE = LocalDate.parse("2017-08-07");

    private static LocalDate VALIDFROMDATE = LocalDate.parse("2016-08-07");

    private static final PageImpl<PriceListingByStartDate> priceList = PriceFactory.getPriceListByValidFromDate();

    PageImpl<Price> priceListByLastUpdatedDate = PriceFactory.getMappedPriceListByLastUpdatedDate();

    private static final String LASTUPDATEDSTARTDATE = "2017-08-07";

    private static final String LASTUPDATEDTODATE = "2017-11-10";

    @Autowired
    private UserConfig userConfig;

    static final String DEFAULT_PRICE_ID = "123400";

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = baseUrl + port + priceServiceUri + productId;
        currentPricePath = baseUrl + port + priceServiceUri + currentServiceUri + productId + slash + nodeId;
        priceListPath = baseUrl + port + priceServiceUri + priceListUri + level + NODEID_21 + "?startDate=" + VALIDFROMDATE + "&endDate=" + VALIDTODATE + "&page=1&size=2";
        when(mockPriceService.isValidNodeId(anyString(), any(PriceEnums.Level.class), anyString())).thenReturn(true);
        priceListByLastUpdatedDatePath = baseUrl + port + priceServiceUri + priceListByLastUpdatedUri + "?updatedFromDate=" + LASTUPDATEDSTARTDATE + "&updatedToDate=" + LASTUPDATEDTODATE + "&page=0&size=2";
    }

    @Test
    @DisplayName("Should Get Price")
    public void shouldGetPrice() {
        when(mockPriceService.getPrice(productId)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPrice()));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    @DisplayName("Should Get Promotional Price")
    public void shouldGetPromotionalPrice() {
        when(mockPriceService.getPrice(productId)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPromotionalPrice()));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId)).body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].promotion", equalTo("0500033780"));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    @DisplayName("Should Get Average Amount")
    public void shouldGetAverageAmount() {
        when(mockPriceService.getPrice(productId)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPromotionalPrice()));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId)).body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].averageAmount", equalTo(120.3));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    @DisplayName("Should Throw Exception If Organisation Price Not Found")
    public void shouldThrowExceptionIfOrganisationPriceNotFound() {
        when(mockPriceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, today)).thenThrow(new NoPriceFoundException(errorMessage));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(currentPricePath).then().statusCode(HttpStatus.SC_NOT_FOUND).body(message, containsString(errorMessage)).and().body(message, containsString("Error Reference:"));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    @DisplayName("Should Get Current Price At Organisation Level")
    public void shouldGetCurrentPriceAtOrganisationLevel() {
        when(mockPriceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getOrganisationPrice(productId), today));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(currentPricePath).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    @DisplayName("Should Get Price For Zmsp Condition Type")
    public void shouldGetPriceForZmspConditionType() {
        final String path = baseUrl + port + priceServiceUri + "minPrice/" + productId + slash + level + slash + minPriceNodeId;
        when(mockPriceService.getPrice(productId, PriceEnums.Level.PRICELIST, minPriceNodeId, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceWithConditionTypeZmsp(productId)));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }

    @Test
    @DisplayName("Should Get Current Price")
    public void shouldGetCurrentPrice() {
        when(mockPriceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getStorePrice(DEFAULT_PRICE_ID, nodeId), today));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(currentPricePath).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    @DisplayName("Should Get Current Price With Tpr Details")
    public void shouldGetCurrentPriceWithTprDetails() {
        when(mockPriceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getBasicTprPrice(DEFAULT_PRICE_ID, nodeId), today));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(currentPricePath).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId)).body("tprType", equalTo("0004"));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    @DisplayName("Should Get Price For Price List With Tpr Details")
    public void shouldGetPriceForPriceListWithTprDetails() {
        final String path = baseUrl + port + priceServiceUri + "retailPrice/" + productId + slash + level + slash + NODEID_01;
        when(mockPriceService.getPrice(productId, PriceEnums.Level.PRICELIST, NODEID_01, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceListTprPrice(productId)));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId)).body(JsonSchemaValidator.matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json")).body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].tprType", equalTo("0004"));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }

    @Test
    @DisplayName("Should Get Store Price For Price List With Tpr Details")
    public void shouldGetStorePriceForPriceListWithTprDetails() {
        final String path = baseUrl + port + priceServiceUri + "retailPrice/" + productId + slash + LEVEL_STORE + slash + NODEID_STORE;
        when(mockPriceService.getPrice(productId, PriceEnums.Level.STORE, NODEID_STORE, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceListTprPrice(productId)));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId)).body(JsonSchemaValidator.matchesJsonSchemaInClasspath("contract/raml/responses/get-price-200.schema.json")).body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].tprType", equalTo("0004"));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }

    @Test
    @DisplayName("Should Throw Date Format Exception")
    public void shouldThrowDateFormatException() {
        when(mockPriceService.getPrice(productId)).thenThrow(new NoPriceFoundException(errorMessage));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_NOT_FOUND).body(message, containsString(errorMessage)).and().body(message, containsString("Error Reference:"));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    @DisplayName("Should Throw No Price Found Exception")
    public void shouldThrowNoPriceFoundException() {
        when(mockPriceService.getPrice(productId)).thenThrow(new NoPriceFoundException(errorMessage));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_NOT_FOUND).body(message, containsString(errorMessage));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    @DisplayName("Should Throw Internal Server Error For Db Down Exception")
    public void shouldThrowInternalServerErrorForDbDownException() {
        when(mockPriceService.getPrice(productId)).thenThrow(new MongoException(hiddenErrorMessage));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(message, not(containsString(errorMessage)));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    @DisplayName("Should Throw Internal Server Error For Error Handled By Response Entity Exception Handler")
    public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
        when(mockPriceService.getPrice(productId)).thenThrow(new AsyncRequestTimeoutException());
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE).body(message, not(containsString(hiddenErrorMessage))).and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
        verify(mockPriceService, times(1)).getPrice(anyString());
    }

    @Test
    @DisplayName("Should Throw Bad Request Exception")
    public void shouldThrowBadRequestException() {
        final String path = baseUrl + port + priceServiceUri + "admin/labelType/" + productId;
        when(mockAdminPriceService.updateLabelType(anyString(), anyString())).thenThrow(new IllegalArgumentException(errorMessage));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_INVALID_LABEL_TYPE_JSON).post(path).then().statusCode(HttpStatus.SC_BAD_REQUEST).body(message, containsString(errorMessage)).and().body(message, containsString("Error Reference:"));
        verify(mockAdminPriceService, times(1)).updateLabelType(anyString(), anyString());
    }

    // price listing by validfrom date
    @Test
    @DisplayName("Should Get Pricelist By Valid From Date")
    public void shouldGetPricelistByValidFromDate() throws JSONException, IOException {
        PageRequest pageRequest = PageRequest.of(1, 2);
        when(mockPriceService.isValidStartDateRange(VALIDFROMDATE, VALIDTODATE)).thenReturn(true);
        when(mockPriceService.getPricesByStartDate(PriceEnums.Level.PRICELIST, NODEID, VALIDFROMDATE, VALIDTODATE, pageRequest)).thenReturn(priceList);
        int exp = (int) priceList.getTotalElements();
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(priceListPath).then().statusCode(HttpStatus.SC_OK).body("totalElements", equalTo(exp));
        verify(mockPriceService, times(1)).getPricesByStartDate(PriceEnums.Level.PRICELIST, NODEID, VALIDFROMDATE, VALIDTODATE, pageRequest);
    }

    @Test
    @DisplayName("Should Validate Raml For Api Console")
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
    }

    @Test
    @DisplayName("Should Get Pricelist By Last Updated Date")
    public void shouldGetPricelistByLastUpdatedDate() throws JSONException, IOException {
        PageRequest pageRequest = PageRequest.of(0, 2);
        when(mockPriceService.getPriceListingByLastUpdatedDate(LASTUPDATEDSTARTDATE, LASTUPDATEDTODATE, pageRequest)).thenReturn(priceListByLastUpdatedDate);
        int exp = (int) priceListByLastUpdatedDate.getTotalElements();
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(priceListByLastUpdatedDatePath).then().statusCode(HttpStatus.SC_OK).body("totalElements", equalTo(exp));
        verify(mockPriceService, times(1)).getPriceListingByLastUpdatedDate(LASTUPDATEDSTARTDATE, LASTUPDATEDTODATE, pageRequest);
    }

    @Test
    @DisplayName("Should Get Current Price Withfoods Last Retail Price Details")
    public void shouldGetCurrentPriceWithfoodsLastRetailPriceDetails() {
        when(mockPriceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getFoodsLastRetailPrice(DEFAULT_PRICE_ID, nodeId), today));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(currentPricePath).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId)).body("foodsLastRetailPrice", equalTo("20"));
        verify(mockPriceService, times(1)).getCurrentPrice(anyString(), any(), anyString(), any());
    }

    @Test
    @DisplayName("Should Get Retail Price Withfoods Last Retail Price Details")
    public void shouldGetRetailPriceWithfoodsLastRetailPriceDetails() {
        final String path = baseUrl + port + priceServiceUri + "retailPrice/" + productId + slash + level + slash + NODEID_01;
        when(mockPriceService.getPrice(productId, PriceEnums.Level.PRICELIST, NODEID_01, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPriceListFoodsLastRetailPrice(productId)));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(path).then().statusCode(HttpStatus.SC_OK).body(PRODUCTID, equalTo(productId)).body("priceHierarchies[0].priceByCurrency[0].priceInfoList[0].foodsLastRetailPrice", equalTo(20));
        verify(mockPriceService, times(1)).getPrice(anyString(), any(), anyString(), any(), any());
    }
}

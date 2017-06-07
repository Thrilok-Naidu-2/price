package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PriceControllerTest {

    private static final String PRICE_PATH = "/api/prices/v1/";

    private static final String PRICE_LISTING_PATH = PRICE_PATH + "listing?page=0&size=2";

    private static final String ARTICLE_NO = "123400";

    private static final String PRICE_HIERARCHY = "OUTLET";

    private static final String START_DATE = "2017-11-01";

    private static final String END_DATE = "2017-11-23";

    private static final String RETAIL_PRICE_PATH = "/api/prices/v1/retailPrice/123400/OUTLET";

    private static final String RETAIL_PRICE_PATH_DATES = "/api/prices/v1/retailPrice/current/123400/OUTLET?startDate=2017-11-01&endDate=2017-11-23";

    private static final String NO_PRICE_WITH_PRICE_1234_FOUND = "No price with price ID" + ARTICLE_NO +  "found.";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_XSD = "contract/raml/responses/get-prices-priceId-200.schema.xsd";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_JSON = "contract/raml/responses/get-prices-priceId-200.schema.json";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_200_EXAMPLE_JSON = "contract/raml/responses/get-prices-200.example.json";

    private static final Price defaultPrice = PriceFactory.getPrice();

    private final PriceService priceService = mock(PriceServiceImpl.class);

    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new PriceController(priceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetPriceListingForJson() throws Exception {
        when(priceService.getPricesListings(any())).thenReturn(PriceFactory.getPriceList());

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(PRICE_LISTING_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_200_EXAMPLE_JSON));
    }

    @Test
    public void shouldGetPriceByArticleNoForJson() {
        when(priceService.getPriceByArticleNo(ARTICLE_NO)).thenReturn(defaultPrice);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(PRICE_PATH + ARTICLE_NO)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_JSON));
    }

    @Test
    public void shouldGetPriceByArticleNoForXml() {
        when(priceService.getPriceByArticleNo(ARTICLE_NO)).thenReturn(defaultPrice);

        given()
                .accept(MediaType.APPLICATION_XML_VALUE)
        .when()
                .get(PRICE_PATH + ARTICLE_NO)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_XSD));
    }

    @Test
    public void shouldGet404ForUnavailablePriceByArticleNo() {
        when(priceService.getPriceByArticleNo(ARTICLE_NO)).thenThrow(new NoPriceFoundException(NO_PRICE_WITH_PRICE_1234_FOUND));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(PRICE_PATH + ARTICLE_NO)
        .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test
    public void shouldGetPriceByArticleNoAndPriceHierarchyForJson() {
        when(priceService.getPriceByArticleNoAndPriceHierarchy(ARTICLE_NO, PRICE_HIERARCHY)).thenReturn(defaultPrice);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_JSON));
    }

    @Test
    public void shouldGetPriceByArticleNoAndPriceHierarchyForXml()  {
        when(priceService.getPriceByArticleNoAndPriceHierarchy(ARTICLE_NO, PRICE_HIERARCHY)).thenReturn(defaultPrice);

        given()
                .accept(MediaType.APPLICATION_XML_VALUE)
        .when()
                .get(RETAIL_PRICE_PATH)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_XSD));
    }

    @Test
    public void shouldGetPriceByArticleNoAndStartdateAndEnddatePriceHierarchyForJson() {
        when(priceService.getPriceByArticleNoAndStartDateAndEndateAndPriceHierarchy(ARTICLE_NO, PRICE_HIERARCHY, START_DATE, END_DATE)).thenReturn(defaultPrice);

        System.out.println(RETAIL_PRICE_PATH_DATES);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(RETAIL_PRICE_PATH_DATES)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_JSON));
    }

    @Test
    public void shouldGetPriceByArticleNoAndStartdateAndEnddatePriceHierarchyForXml() {
        when(priceService.getPriceByArticleNoAndStartDateAndEndateAndPriceHierarchy(ARTICLE_NO, PRICE_HIERARCHY, START_DATE, END_DATE)).thenReturn(defaultPrice);

        given()
                .accept(MediaType.APPLICATION_XML_VALUE)
        .when()
                .get(RETAIL_PRICE_PATH_DATES)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_XSD));
    }
}

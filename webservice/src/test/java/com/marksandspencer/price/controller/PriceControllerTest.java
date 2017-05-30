package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.data.domain.PageImpl;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PriceControllerTest {

    private static final String PRICE_PATH = "/api/prices/v1/";

    private static final String PRICE_HIERARCHY_PATH = "/api/prices/v1/";

    private static final String PRICE_LISTING_PATH = PRICE_PATH + "listing?page=0&size=2";

    private static final String articleNo = "1234";

    private  static final String priceHierarchy = "M&S/Outlet";

    private  static final String NO_PRICE_WITH_PRICE_1234_FOUND = "No price with price ID" + articleNo +  "found.";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_XSD = "contract/raml/get-prices-priceId-200.schema.xsd";

    private  static final String CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_JSON = "contract/raml/get-prices-priceId-200.schema.json";

    private  static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common-error-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRICES_200_EXAMPLE_JSON = "contract/raml/get-prices-200.example.json";

    private static final Price defaultPrice = PriceFactory.getPrice();

    private static final PageImpl<PriceListing> defaultProductList = PriceFactory.getPriceList();

    private static final PriceService priceService = mock(PriceServiceImpl.class);

    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new PriceController(priceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetPriceListingForJson() throws Exception {
        when(priceService.getPricesListings(any())).thenReturn(PriceFactory.getPriceList());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(MockMvcBuilders.standaloneSetup(new PriceController(priceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
                .when().get(PRICE_LISTING_PATH)
                .then().statusCode(HttpStatus.OK.value())
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_200_EXAMPLE_JSON));

        verify(priceService, times(1)).getPricesListings(any());
    }

    @Test
    public void shouldGetPriceByPriceIdForJson() {
        when(priceService.getPriceByArticleNo(articleNo)).thenReturn(defaultPrice);

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_PATH + articleNo).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_JSON));
}

    @Test
    public void shouldGetPriceByArticleNoForXml() {
        when(priceService.getPriceByArticleNo(articleNo)).thenReturn(defaultPrice);

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_PATH + articleNo).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_XSD));
    }

    @Test
    public void shouldGet404ForUnavailablePriceByArticleNo() {
        when(priceService.getPriceByArticleNo(articleNo)).thenThrow(new NoPriceFoundException(NO_PRICE_WITH_PRICE_1234_FOUND));

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_PATH + articleNo).then().statusCode(HttpStatus.NOT_FOUND.value()).assertThat()
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Ignore
    @Test
    public void shouldGetPriceByArticleNoAndPriceHierarchyForJson(){
        when(priceService.getPriceByArticleNoAndPriceHierarchy(articleNo, priceHierarchy)).thenReturn(defaultPrice);

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_HIERARCHY_PATH + articleNo + priceHierarchy).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_JSON));
    }

    @Ignore
    @Test
    public void shouldGetPriceByArticleNoAndPriceHierarchyForXML(){
        when(priceService.getPriceByArticleNoAndPriceHierarchy(articleNo, priceHierarchy)).thenReturn(defaultPrice);

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_HIERARCHY_PATH + articleNo + priceHierarchy).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesXsdInClasspath(CONTRACT_RAML_RESPONSES_GET_PRICES_PRICEID_200_XSD));
    }

    @Ignore
    @Test
    public void shouldGetPriceByArticleNoAndStartdateAndEnddatePriceHierarchyForJson(){

    }

    @Ignore
    @Test
    public void shouldGetPriceByArticleNoAndStartdateAndEnddatePriceHierarchyForXml(){

    }
}

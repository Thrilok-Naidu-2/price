package com.marksandspencer.price.controller;

import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.impl.PriceServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.picocontainer.annotations.Inject;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

    private RestAssuredMockMvc mockMvc;

    private static final String PRICE_PATH = "/api/prices/v1/";

    private static final String PRICE_HIERARCHY_PATH = "/api/prices/v1/";

    private final String priceId = "1234";

    private final String priceHierarchy = "M&S/Outlet";


    @InjectMocks
    private PriceController priceController;

    @Inject
    private PageableHandlerMethodArgumentResolver pageableArgumentResolver;

    @Test
    public void shouldGetPriceListingForJson() throws Exception {
        final PriceServiceImpl priceService = mock(PriceServiceImpl.class);
        when(priceService.getPricesListings(any())).thenReturn(PriceFactory.getPriceList());
        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(MockMvcBuilders.standaloneSetup(new PriceController(priceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
                .when().get(PRICE_PATH + "listing" + "?page=0&size=2")
                .then().statusCode(HttpStatus.OK.value())
                .assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-prices-200.example.json"));
        verify(priceService, times(1)).getPricesListings(any());
    }

    @Test
    public void shouldGetPriceByPriceIdForJson() {
        final PriceServiceImpl priceService = mock(PriceServiceImpl.class);
        when(priceService.getPriceByPriceId(priceId)).thenReturn(PriceFactory.getPrice());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new PriceController(priceService))
            .when().get(PRICE_PATH + priceId).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-prices-priceId-200.schema.json"));
}

    @Test
    public void shouldGetPriceByPriceIdForXml() {
        final PriceServiceImpl priceService = mock(PriceServiceImpl.class);
        when(priceService.getPriceByPriceId(priceId)).thenReturn(PriceFactory.getPrice());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_PATH + priceId).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-prices-priceId-200.schema.xsd"));
    }

    @Test
    public void shouldGet404ForUnavailablePriceByPriceId() {
        final PriceServiceImpl priceService = mock(PriceServiceImpl.class);
        when(priceService.getPriceByPriceId(priceId)).thenThrow(new NoPriceFoundException("No price with price ID " + priceId + " found."));

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_PATH + priceId).then().statusCode(HttpStatus.NOT_FOUND.value()).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/common-error-response.schema.json"));
    }

    @Ignore
    @Test
    public void shouldGetPriceByPriceIdAndPriceHierarchyForJson(){
        final PriceServiceImpl priceService = mock(PriceServiceImpl.class);
        when(priceService.getPriceByIdAndPriceHierarchy(priceId, priceHierarchy)).thenReturn(PriceFactory.getPrice());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_HIERARCHY_PATH + priceId + priceHierarchy).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-prices-priceId-200.schema.json"));
    }

    @Ignore
    @Test
    public void shouldGetPriceByPriceIdAndPriceHierarchyForXML(){
        final PriceServiceImpl priceService = mock(PriceServiceImpl.class);
        when(priceService.getPriceByIdAndPriceHierarchy(priceId, priceHierarchy)).thenReturn(PriceFactory.getPrice());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new PriceController(priceService))
                .when().get(PRICE_HIERARCHY_PATH + priceId + priceHierarchy).then().statusCode(HttpStatus.OK.value()).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-prices-priceId-200.schema.xsd"));
    }

}

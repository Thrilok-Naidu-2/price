package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.AdminPriceService;
import com.marksandspencer.price.service.impl.AdminPriceServiceImpl;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AdminPriceControllerTest {

    private static final String PRICE_PATH = "/api/prices/v1/admin/";

    private static final String PRODUCT_ID = "87654321";

    private static final String NO_PRICE_WITH_PRICE_ID_FOUND = "No price with price ID" + PRODUCT_ID +  "found.";

    private static final String CONTRACT_RAML_RESPONSES_GET_ADMIN_PRICE_PRICEID_200_JSON = "contract/raml/responses/get-admin-product-200.schema.json";

    private static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final AdminPrice defaultPrice = PriceFactory.getAdminPrice();

    private final AdminPriceService adminPriceService = mock(AdminPriceServiceImpl.class);

    @Before
    public void setup() {
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new AdminPriceController(adminPriceService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver());
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
    }

    @Test
    public void shouldGetPriceByProductIdForJson() {
        when(adminPriceService.getAdminPriceByProductId(PRODUCT_ID)).thenReturn(defaultPrice);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(PRICE_PATH + PRODUCT_ID)
        .then()
                .statusCode(HttpStatus.OK.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_ADMIN_PRICE_PRICEID_200_JSON));
    }

    @Test
    public void shouldGet404ForUnavailablePriceByProdId() {
        when(adminPriceService.getAdminPriceByProductId(PRODUCT_ID)).thenThrow(new NoPriceFoundException(NO_PRICE_WITH_PRICE_ID_FOUND));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
        .when()
                .get(PRICE_PATH + PRODUCT_ID)
        .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

}

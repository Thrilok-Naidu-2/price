package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.price.service.PriceMetaService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.CoreMatchers.containsString;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DisplayName("Exception Controller Test")
public class ExceptionControllerTest {

    private static final String PRICE_META_API_URI = "/meta/v1/iDoc/count";

    private static final String META_SERVICE_PATH = "/api/meta/gettabdata";

    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private UserConfig userConfig;

    @LocalServerPort
    private int port;

    private String path;

    private PriceMetaService priceMetaService;

    private StandaloneMockMvcBuilder mockMvcBuilder;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        path = priceConfig.getEndpoint() + ":" + port + "/api";
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    @Test
    @DisplayName("Test No Resource Found Json")
    public void testNoResourceFoundJson() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/wrong").then().statusCode(HttpStatus.NOT_FOUND.value()).body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test
    @DisplayName("Test No Method Type Json")
    public void testNoMethodTypeJson() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).patch(path + PRICE_META_API_URI).then().statusCode(HttpStatus.METHOD_NOT_ALLOWED.value()).header("Allow", containsString("GET"));
    }

    @Test
    @DisplayName("Throws Unauthorised Ui Json")
    public void throwsUnauthorisedUiJson() {
        RestAssured.authentication = basic("wrong", "wrong");
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + META_SERVICE_PATH).then().statusCode(HttpStatus.UNAUTHORIZED.value()).body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }
}

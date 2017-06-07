package com.marksandspencer.price.controller;

import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.SecurityConfig;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.matcher.RestAssuredMatchers.matchesXsdInClasspath;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ExceptionControllerTest {

    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private SecurityConfig securityConfig;

    @LocalServerPort
    private int port;

    private static final String WRONG = "wrong";

    private  static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON = "contract/raml/common/common-error-response.schema.json";

    private  static final String CONTRACT_RAML_COMMON_ERROR_RESPONSE_XSD = "contract/raml/common/common-error-response.schema.xsd";

    private  static final String LISTINGS_PATH = "/prices/v1/listing";

    private  static final String WRONG_PATH = "/wrong";

    private  static final String API_PATH = "/api";

    private String path;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        path = priceConfig.getEndpoint() + ":" + port + API_PATH;
        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    @Test()
    public void throwsUnauthorisedJson() {
		RestAssured.authentication = basic(WRONG, WRONG);
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + LISTINGS_PATH)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test()
    public void throwsUnauthorisedXml() {
		RestAssured.authentication = basic(WRONG, WRONG);
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).get(path + LISTINGS_PATH)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesXsdInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_XSD));
    }

    @Test()
    public void testNoResourceFoundJson() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + WRONG_PATH)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_JSON));
    }

    @Test()
    public void testNoResourceFoundXml() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).get(path + WRONG_PATH)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesXsdInClasspath(CONTRACT_RAML_COMMON_ERROR_RESPONSE_XSD));
    }
}

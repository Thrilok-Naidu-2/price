package com.marksandspencer.price;

import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.price.domain.DataIntegrityResult;
import com.marksandspencer.price.factory.PriceMetaFactory;
import com.marksandspencer.price.repository.PriceMetaRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext
public class AcceptanceTest {


    private static final String PRICE_META_URI = "/api/meta/v1/";

    private static final String COUNT_URI = "iDoc/count";

    private static final String INTERFACE_TYPE = "I0020";

    private List<DataIntegrityResult> dataIntegrityResults;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private PriceMetaRepository priceMetaRepository;

    @LocalServerPort
    private int port;

    private String path;

    private int initialData;

    private DataIntegrityResult testData = buildTestDataIntegrityResult();

    private DataIntegrityResult buildTestDataIntegrityResult() {
        return PriceMetaFactory.getDataIntegrityResult();
    }

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {

        path = priceConfig.getEndpoint() + ":" + port + PRICE_META_URI + COUNT_URI;
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

        dataIntegrityResults = new ArrayList<>();
        initialData = (int) priceMetaRepository.count();
        dataIntegrityResults.add(testData);
        priceMetaRepository.save(testData);

    }

    @After
    public void tearDown() {

        if (dataIntegrityResults != null && dataIntegrityResults.size() > 0) {

            priceMetaRepository.delete(dataIntegrityResults);
        }

    }

    @Test
    public void shouldGetPriceForContentTypeJson() {

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .queryParam("interfaceType", INTERFACE_TYPE)
        .when()
                .get(path)
        .then()
                .statusCode(HttpStatus.SC_OK)
                .body("count", equalTo(initialData + dataIntegrityResults.size()))
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/webservice-meta-200.schema.json"));
    }

}

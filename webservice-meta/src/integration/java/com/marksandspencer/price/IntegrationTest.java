package com.marksandspencer.price;

import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.price.domain.DataIntegrityResult;
import com.marksandspencer.price.factory.PriceMetaFactory;
import com.marksandspencer.price.repository.PriceMetaRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("dev")
public class IntegrationTest {

    private static final String PRICE_META_URI_PREFIX = "/api/meta/";

    private static final String V1 = "v1/";

    private static final String COUNT_PATH = "iDoc/count";

    private static final String INTERFACE_TYPE = "I0165";

    private List<DataIntegrityResult> dataIntegrityResults;

    @Autowired
    private PriceMetaRepository priceMetaRepository;

    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private UserConfig userConfig;

    @LocalServerPort
    private int port;

    private String path;

    private Long initialData;

    private DataIntegrityResult testData = buildTestDataIntegrityResult();

    private DataIntegrityResult buildTestDataIntegrityResult() {
        return PriceMetaFactory.getDataIntegrityResult();
    }

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Before
    public void setup() {

        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = priceConfig.getEndpoint() + ":" + port + PRICE_META_URI_PREFIX;

        dataIntegrityResults = new ArrayList<>();
        initialData = priceMetaRepository.countByInterfaceType(INTERFACE_TYPE);
        priceMetaRepository.save(testData);
        dataIntegrityResults.add(testData);
    }

    @After
    public void tearDown() {

        if (dataIntegrityResults != null && dataIntegrityResults.size() > 0) {
            priceMetaRepository.delete(dataIntegrityResults);
        }

    }

    @Test
    public void getLocationsCount() {
        given()
                .config(relaxedValidationConfig)
        .when()
                .get(path + V1 + COUNT_PATH + "?interfaceType=" + INTERFACE_TYPE)
        .then()
                .statusCode(HttpStatus.SC_OK);

    }

}
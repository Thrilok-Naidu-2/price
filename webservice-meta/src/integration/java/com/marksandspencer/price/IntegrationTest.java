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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("dev")
@DisplayName("Integration Test")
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

    @BeforeEach
    public void setup() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = priceConfig.getEndpoint() + ":" + port + PRICE_META_URI_PREFIX;
        dataIntegrityResults = new ArrayList<>();
        initialData = priceMetaRepository.countByInterfaceType(INTERFACE_TYPE);
        priceMetaRepository.save(testData);
        dataIntegrityResults.add(testData);
    }

    @AfterEach
    public void tearDown() {
        if (dataIntegrityResults != null && dataIntegrityResults.size() > 0) {
            priceMetaRepository.deleteAll(dataIntegrityResults);
        }
    }

    @Test
    @DisplayName("Get Locations Count")
    public void getLocationsCount() {
        given().config(relaxedValidationConfig).when().get(path + V1 + COUNT_PATH + "?interfaceType=" + INTERFACE_TYPE).then().statusCode(HttpStatus.SC_OK);
    }
}

package com.marksandspencer.price;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.utils.authenticationstub.jwttoken.JwtTokenGenerator;
import com.marksandspencer.utils.authenticationstub.stub.StubService;
import com.marksandspencer.utils.backwardcompatibility.model.SwaggerDifference;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.jose4j.jwt.NumericDate;
import org.jose4j.lang.JoseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static com.marksandspencer.utils.backwardcompatibility.compare.ContractDiffUtil.compareResults;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
public class SwaggerContractTest {

    static final String SWAGGER_V2_APIDOCS_PATH = "/v2/api-docs";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private PriceConfig priceConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;

    private JsonNode oldSpec;

    private JsonNode newSpec;

    private static final String AUTHORIZATION = "Authorization";

    @Autowired
    private StubService stubService;

    private String token;

    @Value("${azure.ad.tenantId}")
    private String tenantId;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("appender", "logstashConsoleAppender");
    }

    @BeforeEach
    public void doFirst() throws JoseException {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = priceConfig.getEndpoint() + ":" + port;

        NumericDate numericDate = NumericDate.now();
        numericDate.addSeconds(3600);

        JwtTokenGenerator jwtTokenGenerator = new JwtTokenGenerator(stubService, tenantId, numericDate, issuerUri);
        token = jwtTokenGenerator.generateJwtToken();

        newSpec = given().header(AUTHORIZATION, "Bearer " + token).config(relaxedValidationConfig).get(path + SWAGGER_V2_APIDOCS_PATH).body().as(JsonNode.class);
        oldSpec = given().config(relaxedValidationConfig).get(primaryHost + SWAGGER_V2_APIDOCS_PATH).body().as(JsonNode.class);
    }

    @Test
    void testSwaggerDocsBackwardCompatibility() {
        final SwaggerDifference swaggerDifference = compareResults(oldSpec, newSpec);
        assertAll(
                () -> assertThat("Deleted paths:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getDeletePathList())),
                () -> assertThat("Edited parameters to required:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getEditParamRequiredList())),
                () -> assertThat("Deleted parameters:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getDeleteParamList())),
                () -> assertThat("Added required parameters:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getAddRequiredParamList())),
                () -> assertThat("Deleted response object property:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getDeleteObjectPropertyList())),
                () -> assertThat("Edited response object property type:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getEditObjectPropertyTypeList())),
                () -> assertThat("Edited request parameter type:" + swaggerDifference.getDeletePathList(), isEmpty(swaggerDifference.getEditParamTypeList()))
        );
    }

}

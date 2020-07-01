package com.marksandspencer.price;

import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.WholesalePriceService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = { "security.basic.enabled = false" })
@DirtiesContext
@DisplayName("Whole Sale Price Acceptance Test")
public class WholeSalePriceAcceptanceTest {

    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost:";

    private String priceServiceUri = "/api/prices/v1/";

    private String wholesaleServiceUri = "wholesalePrice/";

    private String wholeSalePricePath = "";

    private String wholeSalePricePath1 = "";

    @MockBean(name = "wholesalePriceService")
    private WholesalePriceService mockWholesalePriceService;

    @MockBean(name = "priceService")
    private PriceService mockPriceService;

    private final String productId = "123400";

    private final String nodeId = "2002";

    private static final String InvalidProductId = "00000000006017487";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String message = "message";

    private static final String level = "PRICELIST";

    private static final String errorMessage = "test error message that should be output in response body";

    @Autowired
    private UserConfig userConfig;

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        wholeSalePricePath = baseUrl + port + priceServiceUri + wholesaleServiceUri + productId + "/" + level + "/" + nodeId;
        when(mockPriceService.isValidNodeId(anyString(), any(PriceEnums.Level.class), anyString())).thenReturn(true);
    }

    @Test
    @DisplayName("Should Get Wholesale Price")
    public void shouldGetWholesalePrice() {
        when(mockWholesalePriceService.getWholesalePrice(productId, PriceEnums.Level.PRICELIST, nodeId, null, null)).thenReturn(PriceMapper.mapPrice(PriceFactory.getWholesalePrice()));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(wholeSalePricePath).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
        verify(mockWholesalePriceService, times(1)).getWholesalePrice(productId, PriceEnums.Level.PRICELIST, nodeId, null, null);
    }

    @Test
    @DisplayName("Should Throw No Price Found Exception For Wholesale")
    public void shouldThrowNoPriceFoundExceptionForWholesale() {
        wholeSalePricePath1 = baseUrl + port + priceServiceUri + wholesaleServiceUri + InvalidProductId + "/" + level + "/" + nodeId;
        when(mockWholesalePriceService.getWholesalePrice(InvalidProductId, PriceEnums.Level.PRICELIST, nodeId, null, null)).thenThrow(new NoPriceFoundException(errorMessage));
        given().config(relaxedValidationConfig).contentType(ContentType.JSON).get(wholeSalePricePath1).then().statusCode(HttpStatus.SC_NOT_FOUND).body(message, containsString(errorMessage));
        verify(mockWholesalePriceService, times(1)).getWholesalePrice(InvalidProductId, PriceEnums.Level.PRICELIST, nodeId, null, null);
    }
}

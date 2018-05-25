
package com.marksandspencer.price;

import com.marksandspencer.price.configuration.UserConfig;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.mapper.WholeSalePriceMapper;
import com.marksandspencer.price.service.AdminPriceService;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.service.WholesalePriceService;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.time.LocalDate;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import org.springframework.test.annotation.DirtiesContext;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@DirtiesContext
public class AcceptanceTest {

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String priceServiceUri = "/api/prices/v1/";

	private String path = "";

	private String currentServiceUri = "currentRetailPrice/";

    private String wholesaleServiceUri = "wholesalePrice/";

	private String currentPricePath = "";

    private String wholeSalePricePath = "";

    private String wholeSalePricePath1 = "";

    @MockBean(name = "priceService")
	private PriceService mockPriceService;

    @MockBean(name = "wholesalePriceService")
    private WholesalePriceService mockWholesalePriceService;

	@MockBean(name = "adminPriceService")
	private AdminPriceService mockAdminPriceService;

	private final String productId = "123400";

	private final String nodeId = "2002";

    private static final String InvalidProductId = "00000000006017487";

    private final LocalDate today = LocalDate.now();

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	private static final String BODY_POST_INVALID_LABEL_TYPE_JSON = "{\"labelType\": \"X\"}";

	private static final String message = "message";

    private static final String level = "PRICELIST";

	private static final String errorMessage = "test error message that should be output in response body";

	private static final String hiddenErrorMessage = "test error message that should not be output in response body";


	@Autowired
	private UserConfig userConfig;


/**
	 * Pre-test method to prepare the database for the tests.
	 */

	@Before
	public void setup() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		path = baseUrl + port + priceServiceUri + productId;
		currentPricePath = baseUrl + port + priceServiceUri + currentServiceUri + productId + "/" + nodeId;
        wholeSalePricePath = baseUrl + port + priceServiceUri + wholesaleServiceUri + productId + "/" + level + "/" + nodeId;

    }

	@Test
	public void shouldGetPrice() {
		when(mockPriceService.getPrice(productId)).thenReturn(PriceMapper.mapPrice(PriceFactory.getPrice()));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldGetCurrentPrice() {
		when(mockPriceService.getCurrentPrice(productId, PriceEnums.Level.STORE, nodeId, today)).thenReturn(PriceMapper.mapToCurrentPrice(PriceFactory.getPrice(), nodeId, today));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(currentPricePath).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
		verify(mockPriceService, times(1)).getCurrentPrice(anyString(), anyObject(), anyString(), anyObject());
	}

	@Test
	public void shouldThrowDateFormatException() {
		when(mockPriceService.getPrice(productId)).thenThrow(new NoPriceFoundException(errorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_NOT_FOUND)
				.body(message, containsString(errorMessage))
		.and().body(message, containsString("Error Reference:"));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowNoPriceFoundException() {
		when(mockPriceService.getPrice(productId)).thenThrow(new NoPriceFoundException(errorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_NOT_FOUND)
				.body(message, containsString(errorMessage));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowInternalServerErrorForDbDownException() {
		when(mockPriceService.getPrice(productId)).thenThrow(new MongoException(hiddenErrorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
				.body(message, not( containsString(errorMessage)));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
		when(mockPriceService.getPrice(productId)).thenThrow(new AsyncRequestTimeoutException());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
				.body(message, not( containsString(hiddenErrorMessage)))
				.and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowBadRequestException() {
		final String path = baseUrl + port + priceServiceUri + "admin/labelType/" + productId;
		when(mockAdminPriceService.updateLabelType(anyString(), anyString())).thenThrow(new IllegalArgumentException(errorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.body(BODY_POST_INVALID_LABEL_TYPE_JSON)
				.post(path).then().statusCode(HttpStatus.SC_BAD_REQUEST)
				.body(message, containsString(errorMessage))
		.and().body(message, containsString("Error Reference:"));
		verify(mockAdminPriceService, times(1)).updateLabelType(anyString(), anyString());
	}

	// wholesale price test cases

    @Test
    public void shouldGetWholesalePrice() {
        when(mockWholesalePriceService.getWholesalePrice(productId, PriceEnums.Level.PRICELIST, nodeId, null, null)).thenReturn(WholeSalePriceMapper.mapPrice(PriceFactory.getWholesalePrice()));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(wholeSalePricePath).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
        verify(mockWholesalePriceService, times(1)).getWholesalePrice(productId, PriceEnums.Level.PRICELIST, nodeId, null, null);
    }

    @Test
    public void shouldThrowNoPriceFoundExceptionForWholesale() {
        wholeSalePricePath1 = baseUrl + port + priceServiceUri + wholesaleServiceUri + InvalidProductId + "/" + level + "/" + nodeId;
        when(mockWholesalePriceService.getWholesalePrice(InvalidProductId, PriceEnums.Level.PRICELIST, nodeId, null, null)).thenThrow(new NoPriceFoundException(errorMessage));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(wholeSalePricePath1).then().statusCode(HttpStatus.SC_NOT_FOUND)
                .body(message, containsString(errorMessage));
        verify(mockWholesalePriceService, times(1)).getWholesalePrice(InvalidProductId, PriceEnums.Level.PRICELIST, nodeId, null, null);
    }
}


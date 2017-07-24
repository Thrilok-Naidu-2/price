package com.marksandspencer.price;

import com.marksandspencer.price.configuration.SecurityConfig;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.AdminPriceService;
import com.marksandspencer.price.service.PriceService;
import com.mongodb.MongoException;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.AfterClass;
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

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
public class AcceptanceTest {

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String priceServiceUri = "/api/prices/v1/";

	@MockBean(name = "priceService")
	private PriceService mockPriceService;

	@MockBean(name = "adminPriceService")
	private AdminPriceService mockAdminPriceService;

	private final String productId = "123400";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	private static final String BODY_POST_INVALID_LABEL_TYPE_JSON = "{\"labelType\": \"X\"}";

	private static final String message = "message";

	@Autowired
	private SecurityConfig securityConfig;

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@AfterClass
	public static void tearDownAfterClass() {
		Hystrix.reset();
	}

	@Test
	public void shouldGetPrice() {
		final String path = baseUrl + port + priceServiceUri + productId;
		when(mockPriceService.getPrice(productId)).thenReturn(PriceFactory.getPrice());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowDateFormatException() {
		String errorMessage = "test error message that should be output in response body";
		final String path = baseUrl + port + priceServiceUri + productId;
		when(mockPriceService.getPrice(productId)).thenThrow(new NoPriceFoundException(errorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_NOT_FOUND)
				.body(message, containsString(errorMessage))
		.and().body(message, containsString("Error Reference:"));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowNoPriceFoundException() {
		String errorMessage = "test error message that should be output in response body";
		final String path = baseUrl + port + priceServiceUri + productId;
		when(mockPriceService.getPrice(productId)).thenThrow(new NoPriceFoundException(errorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_NOT_FOUND)
				.body(message, containsString(errorMessage));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowInternalServerErrorForDbDownException() {
		String errorMessage = "test error message that should not be output in response body";
		final String path = baseUrl + port + priceServiceUri + productId;
		when(mockPriceService.getPrice(productId)).thenThrow(new MongoException(errorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR)
				.body(message, not( containsString(errorMessage)));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
		String errorMessage = "test error message that should not be output in response body";
		final String path = baseUrl + port + priceServiceUri + productId;
		when(mockPriceService.getPrice(productId)).thenThrow(new AsyncRequestTimeoutException());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
				.body(message, not( containsString(errorMessage)))
				.and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
		verify(mockPriceService, times(1)).getPrice(anyString());
	}

	@Test
	public void shouldThrowBadRequestException() {
		String errorMessage = "test error message that should be output in response body";
		final String path = baseUrl + port + priceServiceUri + "admin/labelType/" + productId;
		when(mockAdminPriceService.updateLabelType(anyString(), anyString())).thenThrow(new IllegalArgumentException(errorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.body(BODY_POST_INVALID_LABEL_TYPE_JSON)
				.post(path).then().statusCode(HttpStatus.SC_BAD_REQUEST)
				.body(message, containsString(errorMessage))
		.and().body(message, containsString("Error Reference:"));
		verify(mockAdminPriceService, times(1)).updateLabelType(anyString(), anyString());
	}
}

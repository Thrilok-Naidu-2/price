package com.marksandspencer.price;

import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.AfterClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.anyList;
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

	private final String articleNo = "123400";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@AfterClass
	public static void tearDownAfterClass() {
		Hystrix.reset();
	}

	@Test
	public void shouldGetPrice() {
		final String path = baseUrl + port + priceServiceUri + articleNo;
		when(mockPriceService.getPriceByArticleNo(articleNo)).thenReturn(PriceFactory.getPrice());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("articleNo", equalTo(articleNo));
		verify(mockPriceService, times(1)).getPriceByArticleNo(anyString());
	}
}

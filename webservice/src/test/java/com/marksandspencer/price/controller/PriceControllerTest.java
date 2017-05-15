package com.marksandspencer.price.controller;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.picocontainer.annotations.Inject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PriceControllerTest {

	private static final String PRODUCT_PATH = "/api/products/v1/";

	private RestAssuredMockMvc mockMvc;

	@InjectMocks
	private PriceController productController;

	@Inject
	private PageableHandlerMethodArgumentResolver pageableArgumentResolver;

	@Ignore
	@Test
	public void shouldGetPriceListingForJson() throws Exception {
	}

	@Ignore
	@Test
	public void shouldGetPriceByProductIdForJson() {
	}
}

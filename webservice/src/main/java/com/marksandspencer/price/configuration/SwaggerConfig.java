package com.marksandspencer.price.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.builders.RequestParameterBuilder;
import springfox.documentation.service.RequestParameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableWebMvc
public class SwaggerConfig {

	@Value("${price.uuid.key:x-transaction-id}")
	private String appUuidKey;

	/**
	 * Build an api to use for Swagger documentation.
	 *
	 * @return api path built for swagger.
	 */

	@Bean
	public Docket api() {
		RequestParameterBuilder requestParameterBuilder = new RequestParameterBuilder();
		requestParameterBuilder.name(appUuidKey).description("Transaction Id").in("header").required(false);
		List<RequestParameter> requestParameters = new ArrayList<>(1);
		requestParameters.add(requestParameterBuilder.build());
		return new Docket(DocumentationType.OAS_30).globalRequestParameters(requestParameters)
				.select()
				.apis(RequestHandlerSelectors.withClassAnnotation(RestController.class))
				.paths(PathSelectors.any())
				.build();
	}


}

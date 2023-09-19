package com.marksandspencer.price.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.utils.enumconverters.EnumConverterFactory;
import com.marksandspencer.utils.enumconverters.EnumToStringConverter;
import com.marksandspencer.utils.logging.LoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;


@Configuration
@EnableWebMvc
@EnableSpringDataWebSupport
@Order(0)
@ComponentScan(value = {"com.marksandspencer.utils.middleware", "com.marksandspencer.utils.enumconverters" })
public class ApplicationConfig implements WebMvcConfigurer {

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.wholesalePriceCollectionName}")
	private String wholesalePriceCollectionName;

	@Value("${price.uuid.key:x-transaction-id}")
	private String appUuidKey;

	@Override
	public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> argumentResolvers) {
		final PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
		resolver.setFallbackPageable(PageRequest.of(0, 7));
		argumentResolvers.add(resolver);
	}

	@Bean
	public FilterRegistrationBean<LoggingFilter> filterBean() {
		final FilterRegistrationBean<LoggingFilter> filterRegBean = new FilterRegistrationBean<>();
		filterRegBean.setFilter(new LoggingFilter(this.appUuidKey, false));
		filterRegBean.addUrlPatterns("/api/prices/v1/*");
		filterRegBean.setEnabled(Boolean.TRUE);
		filterRegBean.setName("Requestloggingfilter");
		return filterRegBean;
	}

	@Bean
	public TomcatServletWebServerFactory servletContainer() {
		final TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
		final LogbackValve logbackValve = new LogbackValve();
		logbackValve.setFilename("logback-access.xml");
		tomcat.addContextValves(logbackValve);
		return tomcat;
	}

//	@Bean
//	public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDbFactory, MongoMappingContext context,
//									   EnumToStringConverter enumToStringConverter,
//									   EnumConverterFactory converterFactory) {
//
//		MappingMongoConverter mappingMongoConverter = new MappingMongoConverter(new DefaultDbRefResolver(mongoDbFactory), context);
//
//		mappingMongoConverter.setCustomConversions(new CustomConversions(CustomConversions.StoreConversions.NONE, Arrays.asList(enumToStringConverter, converterFactory)));
//
//		MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory, mappingMongoConverter);
//		mappingMongoConverter.afterPropertiesSet();
//
//		return mongoTemplate;
//	}

	@Bean
	public MongoCustomConversions customConversions(EnumToStringConverter enumToStringConverter, EnumConverterFactory enumConverterFactory) {
		List<Object> converterList = new ArrayList<>(2);
		converterList.add(enumToStringConverter);
		converterList.add(enumConverterFactory);
		return new MongoCustomConversions(converterList);
	}

	public String getCollectionName() {
		return collectionName;
	}

	public String getWholesalePriceCollectionName() {
		return wholesalePriceCollectionName;
	}


}

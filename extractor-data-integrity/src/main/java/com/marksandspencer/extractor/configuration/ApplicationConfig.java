package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.thoughtworks.xstream.XStream;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;



@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware", "com.marksandspencer.extractor",
		"com.marksandspencer.utils.xstream"})
public class ApplicationConfig implements WebMvcConfigurer {



	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${spring.data.mongodb.priceCollectionName}")
	private String priceCollectionName;


	@Value("${spring.data.mongodb.wholeSalePriceCollectionName}")
	private String wholeSalePriceCollectionName;

	@Value("${spring.data.mongodb.priceDataIntegrityCollectionName}")
	private String priceDataIntegrityCollectionName;

	@Value("${spring.data.mongodb.priceDataIntegrityResultCollectionName}")
	private String priceDataIntegrityResultCollectionName;

	@Bean
	@Profile("!test")
	public MongoClientURI mongoClientUri(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
	}

	@Bean
	@Profile("!test")
	public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClient(mongoClientUri(databaseConfig, securityConfig));
	}

	@Bean
	@Profile("test")
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		return MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
	}


	@Bean
	public XStream i0882XStream() {
		return XStreamFactory.buildXStream(I0882Message.class);

	}

	@Bean
	public CollectorRegistry collectorRegistry() {
		return CollectorRegistry.defaultRegistry;
	}

	/**
	 * Servlet registration bean.
	 *
	 * @return the servlet registration bean
	 */
	@Bean
	ServletRegistrationBean servletRegistrationBean() {
		DefaultExports.initialize();
		return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
	}

	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:data-integrity.schema.json");
	}

	public String getPriceCollectionName() {
		return priceCollectionName;
	}

	public void setPriceCollectionName(String priceCollectionName) {
		this.priceCollectionName = priceCollectionName;
	}

	public String getWholeSalePriceCollectionName() {
		return wholeSalePriceCollectionName;
	}

	public void setWholesalePriceCollectionName(String wholeSalePriceCollectionName) {
		this.wholeSalePriceCollectionName = wholeSalePriceCollectionName;
	}

	public String getPriceDataIntegrityCollectionName() {
		return priceDataIntegrityCollectionName;
	}

	public void setPriceDataIntegrityCollectionName(String priceDataIntegrityCollectionName) {
		this.priceDataIntegrityCollectionName = priceDataIntegrityCollectionName;
	}

	public String getPriceDataIntegrityResultCollectionName() {
		return priceDataIntegrityResultCollectionName;
	}

	public void setPriceDataIntegrityResultCollectionName(String priceDataIntegrityResultCollectionName) {
		this.priceDataIntegrityResultCollectionName = priceDataIntegrityResultCollectionName;
	}
}

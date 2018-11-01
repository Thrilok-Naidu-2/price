package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClientOptions;
import com.thoughtworks.xstream.XStream;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import io.prometheus.client.CollectorRegistry;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;



@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"})
public class ApplicationConfig implements WebMvcConfigurer {



	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${spring.data.mongodb.priceCollectionName}")
	private String priceCollectionName;


	@Value("${spring.data.mongodb.wholeSalePriceCollectionName}")
	private String wholeSalePriceCollectionName;

	@Bean
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (securityConfig.getAzureConn()) {
			return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		} else {
			return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
		}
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
}

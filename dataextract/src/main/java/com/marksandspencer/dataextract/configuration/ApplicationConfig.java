package com.marksandspencer.dataextract.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.dataextract.logging.LoggingFilter;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.context.embedded.EmbeddedServletContainerFactory;
import org.springframework.boot.context.embedded.tomcat.TomcatEmbeddedServletContainerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

@Configuration
@ComponentScan("com.marksandspencer.utils.middleware")
public class ApplicationConfig {

	@Value("${spring.data.mongodb.retailCollectionName}")
	private String retailCollectionName;

	@Value("${spring.data.mongodb.wholesaleCollectionName}")
	private String wholesaleCollectionName;

	@Value("${spring.data.mongodb.CostPriceCollectionName}")
	private String CostPriceCollectionName;

	@Bean
	public FilterRegistrationBean filterBean() {
		final FilterRegistrationBean filterRegBean = new FilterRegistrationBean();
		filterRegBean.setFilter(new LoggingFilter());
		filterRegBean.addUrlPatterns("/api/prices/v1/*");
		filterRegBean.setEnabled(Boolean.TRUE);
		filterRegBean.setName("Requestloggingfilter");
		return filterRegBean;
	}

	@Bean
	public EmbeddedServletContainerFactory servletContainer() {
		final TomcatEmbeddedServletContainerFactory tomcat = new TomcatEmbeddedServletContainerFactory();
		final LogbackValve logbackValve = new LogbackValve();
		logbackValve.setFilename("logback-access.xml");
		tomcat.addContextValves(logbackValve);
		return tomcat;
	}

	@Bean
	SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
		final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
		springBootMetricsCollector.register();
		return springBootMetricsCollector;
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

	public String getRetailCollectionName() {
		return retailCollectionName;
	}

	public void setRetailCollectionName(String retailCollectionName) {
		this.retailCollectionName = retailCollectionName;
	}

	public String getWholesaleCollectionName() {
		return wholesaleCollectionName;
	}

	public void setWholesaleCollectionName(String wholesaleCollectionName) {
		this.wholesaleCollectionName = wholesaleCollectionName;
	}

	public void setCostPriceCollectionName(String costPriceCollectionName) {
		CostPriceCollectionName = costPriceCollectionName;
	}

	public String getCostPriceCollectionName() {
		return CostPriceCollectionName;
	}

}

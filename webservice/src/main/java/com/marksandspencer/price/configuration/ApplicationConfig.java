package com.marksandspencer.price.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.eventhub.service.EventHubService;
import com.marksandspencer.price.logging.LoggingFilter;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.context.embedded.EmbeddedServletContainerFactory;
import org.springframework.boot.context.embedded.tomcat.TomcatEmbeddedServletContainerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;
import org.thymeleaf.spring4.SpringTemplateEngine;
import org.thymeleaf.spring4.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.Collection;
import java.util.List;

@Configuration
@EnableWebMvc
@EnableCaching
@EnableSpringDataWebSupport
@PropertySource(value = "classpath:/price.properties", ignoreResourceNotFound = true)
@Order(0)
@ComponentScan("com.marksandspencer.utils.middleware")
public class ApplicationConfig extends WebMvcConfigurerAdapter {

	/**
	 * This is used in the Product persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.wholesalePriceCollectionName}")
	private String wholesalePriceCollectionName;

	@Value("${kafka.sendAdminPriceLabelChangeEvent}")
	private boolean sendAdminPriceLabelChangeEvent;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	public String getCollectionName() {
		return collectionName;
	}

	public String getWholesalePriceCollectionName() {
		return wholesalePriceCollectionName;
	}

	public boolean isSendAdminPriceLabelChangeEvent() {
		return sendAdminPriceLabelChangeEvent;
	}

	@Bean
	public EventHubService eventHubService(@Value("${eventhub.sasKey}") final String sasKey,
										   @Value("${eventhub.sasKeyName}") final String sasKeyName,
										   @Value("${eventhub.nameSpaceName}") final String nameSpaceName,
										   @Value("${eventhub.eventHubName}") final String eventHubName) {
		return new EventHubService(sasKey, sasKeyName, nameSpaceName, eventHubName, null);
	}


	@Override
	public void addResourceHandlers(final ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/static/**").addResourceLocations("/static/").setCachePeriod(3600);
		registry.addResourceHandler("swagger-ui.html")
				.addResourceLocations("classpath:/META-INF/resources/");
		registry.addResourceHandler("/webjars/**")
				.addResourceLocations("classpath:/META-INF/resources/webjars/");
	}

	@Override
	public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> argumentResolvers) {
		final PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
		resolver.setFallbackPageable(new PageRequest(0, 7));
		argumentResolvers.add(resolver);
	}

	@Bean
	public MongoClientURI mongoClientUri(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
	}

	@Bean
	public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClient(mongoClientUri(databaseConfig, securityConfig));
	}

	@Bean(name = "templateResolver")
	public ClassLoaderTemplateResolver getTemplateResolver() {
		final ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
		//templateResolver.setPrefix("WEB-INF/views/");
		templateResolver.setSuffix(".html");
		templateResolver.setTemplateMode("HTML5");
		return templateResolver;
	}

	@Bean(name = "templateEngine")
	public SpringTemplateEngine getTemplateEngine() {
		final SpringTemplateEngine templateEngine = new SpringTemplateEngine();
		templateEngine.setTemplateResolver(getTemplateResolver());
		return templateEngine;
	}

	@Bean(name = "viewResolver")
	public ThymeleafViewResolver getViewResolver() {
		final ThymeleafViewResolver viewResolver = new ThymeleafViewResolver();
		viewResolver.setTemplateEngine(getTemplateEngine());
		return viewResolver;
	}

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
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	/*@Bean
	SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
		final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
		springBootMetricsCollector.register();
		return springBootMetricsCollector;
	}*/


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



}

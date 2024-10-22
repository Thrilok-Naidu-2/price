package com.marksandspencer.dataextract.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.utils.logging.LoggingFilter;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
@ComponentScan("com.marksandspencer.utils.middleware")
public class ApplicationConfig implements WebMvcConfigurer {

    @Value("${spring.data.mongodb.retailCollectionName}")
    private String retailCollectionName;

    @Value("${spring.data.mongodb.wholesaleCollectionName}")
    private String wholesaleCollectionName;

    @Value("${spring.data.mongodb.dataExtractStatusCollectionName}")
    private String dataExtractStatusCollectionName;

    @Value("${price.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Value("${spring.data.mongodb.CostPriceCollectionName}")
    private String CostPriceCollectionName;

    @Bean
    public FilterRegistrationBean<LoggingFilter> filterBean() {
        final FilterRegistrationBean<LoggingFilter> filterRegBean = new FilterRegistrationBean<>();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, true));
        filterRegBean.addUrlPatterns("/api/prices/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

    @Bean
    public WebServerFactory servletContainer() {
        final TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
        final LogbackValve logbackValve = new LogbackValve();
        logbackValve.setFilename("logback-access.xml");
        tomcat.addContextValves(logbackValve);
        return tomcat;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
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

    public String getDataExtractStatusCollectionName() {
        return dataExtractStatusCollectionName;
    }

    public void setCostPriceCollectionName(String costPriceCollectionName) {
        CostPriceCollectionName = costPriceCollectionName;
    }

    public String getCostPriceCollectionName() {
        return CostPriceCollectionName;
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.setUseTrailingSlashMatch(true);
    }

}

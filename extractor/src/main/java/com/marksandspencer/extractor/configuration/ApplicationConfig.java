package com.marksandspencer.extractor.configuration;

import com.mongodb.DBCollection;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.Collection;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan
public class ApplicationConfig  extends WebMvcConfigurerAdapter {

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    public String getCollectionName() {
        return collectionName;
    }

    @Bean
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        }
    }

    @Bean
    public DBCollection getCollection(final SecurityConfig securityConfig, final DatabaseConfig dbConfig) {
        if (securityConfig.getAzureConn()) {
            return getDocumentDbCollection(securityConfig, dbConfig);
        } else {
            return getMongoCollection(securityConfig, dbConfig);
        }
    }

    public DBCollection getMongoCollection(final SecurityConfig securityConfig, final DatabaseConfig dbConfig) {
        final MongoClient mongoClient = new MongoClient(dbConfig.getHost(), mongoClientOptions(securityConfig));
        final MongoOperations mongoTemplate = new MongoTemplate(mongoClient, dbConfig.getDatabase());
        final DBCollection dbCollection =  mongoTemplate.getCollection(dbConfig.getCollectionName());
        return dbCollection;
    }

    public DBCollection getDocumentDbCollection(final SecurityConfig securityConfig, final DatabaseConfig dbConfig) {
        final String connectionString = "mongodb://" + dbConfig.getUsername() + ":"
                + dbConfig.getPassword() + "@" + dbConfig.getHost() + ":"
                + dbConfig.getPort() + "/ssl=true";

        final MongoClientURI uri = new MongoClientURI(connectionString, new MongoClientOptions.Builder(mongoClientOptions(securityConfig)));
        final MongoClient mongoClient = new MongoClient(uri);
        final MongoOperations mongoTemplate = new MongoTemplate(mongoClient, dbConfig.getDatabase());
        final DBCollection dbCollection =  mongoTemplate.getCollection(dbConfig.getCollectionName());
        return dbCollection;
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

}

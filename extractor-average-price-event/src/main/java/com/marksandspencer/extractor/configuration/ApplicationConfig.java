package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;


import com.marksandspencer.extractorevents.handler.MessageHandler;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import com.marksandspencer.extractorevents.kafka.domain.KafkaEventMessage;
import com.marksandspencer.extractorevents.parser.MessageParser;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;


@EnableWebMvc
@EnableCaching
@Configuration
@Order(0)
@ComponentScan(value = {"com.marksandspencer.extractor", "com.marksandspencer.utils.middleware"})
public class ApplicationConfig implements WebMvcConfigurer {

    /**
     * This is used in the Live Price persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;


    @Bean
    @Profile("!acceptanceTest")
    public MongoClientURI mongoClientUri(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    @Profile("!acceptanceTest")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
        return new MongoClient(mongoClientUri(databaseConfig, securityConfig));
    }

    @Bean
    @Profile("acceptanceTest")
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        return MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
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
    MessageHandler updateEventMessageHandler(MessageParser parser, KafkaEventMessage kafkaEventMessage) {
        return new MessageHandler(parser, kafkaEventMessage);
    }

    @Bean
    public KafkaEventMessage kafkaEventMessage() {
        return new AveragePriceUpdateEventMessage();
    }

    @Bean
    public String getString() {
        return new String();
    }


    //For testing purpose
    @Bean
    public GenericListener genericListener(MessageHandler updateEventMessageHandler) {
        return new GenericListener(updateEventMessageHandler);
    }
}

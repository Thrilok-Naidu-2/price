package com.marksandspencer.extractor.configuration;

import com.mongodb.DBCollection;
import com.mongodb.MongoClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

@EnableWebMvc
@EnableCaching
@Configuration
public class ApplicationConfig  extends WebMvcConfigurerAdapter {

    @Value("${spring.data.mongodb.host}")
    private String databaseUrl;

    @Value("${spring.data.mongodb.database}")
    private String database;

    @Bean
    public DBCollection getCollection(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return new DatabaseConfig().getDocumentDbCollection();
        } else {
            return getMongoCollection();
        }
    }

    public DBCollection getMongoCollection() {
        final MongoClient mongoClient = new MongoClient(databaseUrl);
        final MongoOperations mongoTemplate = new MongoTemplate(mongoClient, database);
        final DBCollection dbCollection =  mongoTemplate.getCollection("Price");
        return dbCollection;
    }

}

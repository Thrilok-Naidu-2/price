package com.marksandspencer.extractor.configuration;

import com.mongodb.DBCollection;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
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

    @Bean
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return MongoClientOptions.builder().sslEnabled(true).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).build();
        }
    }

    @Bean
    public DBCollection getCollection(final SecurityConfig securityConfig, final DatabaseConfig dbConfig) {
        if (securityConfig.getAzureConn()) {
            return getDocumentDbCollection(dbConfig);
        } else {
            return getMongoCollection(dbConfig);
        }
    }

    public DBCollection getMongoCollection(final DatabaseConfig dbConfig) {
        final MongoClient mongoClient = new MongoClient(dbConfig.getHost());
        final MongoOperations mongoTemplate = new MongoTemplate(mongoClient, dbConfig.getDatabase());
        final DBCollection dbCollection =  mongoTemplate.getCollection("Price");
        return dbCollection;
    }

    public DBCollection getDocumentDbCollection(final DatabaseConfig dbConfig) {
        final String connectionString = "mongodb://" + dbConfig.getUsername() + ":"
                + dbConfig.getPassword() + "@" + dbConfig.getHost() + ":"
                + dbConfig.getPort() + "/ssl=true";

        final MongoClient mongoClient = new MongoClient(new MongoClientURI(connectionString));
        final MongoOperations mongoTemplate = new MongoTemplate(mongoClient, dbConfig.getDatabase());
        final DBCollection dbCollection =  mongoTemplate.getCollection("Price");
        return dbCollection;
    }

}

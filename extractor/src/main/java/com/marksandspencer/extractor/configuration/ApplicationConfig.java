package com.marksandspencer.extractor.configuration;

import com.mongodb.DBCollection;
import com.mongodb.DBCursor;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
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
    private String databaseName;

    @Bean
    @Profile( {"prod"})
    public MongoClientOptions mongoClientOptions() {
        return MongoClientOptions.builder().sslEnabled(true).build();
    }


  /*  @Bean
    public MongoOperations mongoTemplate(){
        MongoOperations mongoOperations =
                new MongoTemplate(new MongoClient("127.0.0.1"),"regDB");
        return mongoOperations;
    }*/

    @Bean
    public DBCollection mongoCollection() {
        final String connectionString = "mongodb://registry-account-01:quGeJ3hRa9hlzInxRhogMU2G8dTe4T53NWJMuIQsrC8h7rLgVS7HljuGL7i56eeetyps6fQ1IzAeaQ7U6sdq4A==@registry-account-01.documents.azure.com:10255/?ssl=true&replicaSet=globaldb";
        final MongoClient mongoClient = new MongoClient(new MongoClientURI(connectionString));
        final MongoOperations mongoTemplate = new MongoTemplate(mongoClient, "regDB");
        final DBCollection dbCollection =  mongoTemplate.getCollection("price");

        return dbCollection;

    }


}

package com.marksandspencer.extractor.configuration;

import com.mongodb.DBCollection;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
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
        final MongoOperations mongoOperations =
                new MongoTemplate(new MongoClient(databaseUrl), databaseName);
        return mongoOperations.getCollection(Constant.collectionName);
    }


}

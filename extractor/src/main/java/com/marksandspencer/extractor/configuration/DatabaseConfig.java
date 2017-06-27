package com.marksandspencer.extractor.configuration;

import com.mongodb.DBCollection;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration("DatabaseConfig")
@Profile( {"prod"})
public class DatabaseConfig {

	@Value("${spring.data.mongodb.host}")
	private String databaseUrl;

	@Value("${spring.data.mongodb.database}")
	private String database;

	@Value("${spring.data.mongodb.username}")
	private String username;

	@Value("${spring.data.mongodb.password}")
	private String password;

	@Value("${spring.data.mongodb.port}")
	private String databasePort;

	public DBCollection getDocumentDbCollection() {
		final String connectionString = "mongoDB://" + username + ":" + password + "@" + databaseUrl + ":" + databasePort + "/ssl=true";
		final MongoClient mongoClient = new MongoClient(new MongoClientURI(connectionString));
		final MongoOperations mongoTemplate = new MongoTemplate(mongoClient, database);
		final DBCollection dbCollection =  mongoTemplate.getCollection("Price");
		return dbCollection;
	}

}

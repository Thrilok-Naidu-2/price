package com.marksandspencer.processor.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration("DatabaseConfig")
@ConfigurationProperties(prefix = "spring.data.mongodb")
public class DatabaseConfig {

	private  String host;

	private String database;

	private  String port;

	private  String username;

	private  String password;

	private String collectionName;

	private Boolean nativeMongo;

	public  String getDatabase() {
		return database;
	}

	public  void setDatabase(final String database) {
		this.database = database;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(final String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(final String password) {
		this.password = password;
	}

	public String getHost() {
		return host;
	}

	public void setHost(final String host) {
		this.host = host;
	}

	public String getPort() {
		return port;
	}

	public void setPort(final String port) {
		this.port = port;
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

	public Boolean getNativeMongo() {
		return nativeMongo;
	}

	public void setNativeMongo(final Boolean nativeMongo) {
		this.nativeMongo = nativeMongo;
	}
}

package com.marksandspencer.stacktest.configuration;

import com.marksandspencer.stacktest.helper.HttpUtils;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import nl.altindag.ssl.SSLFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.net.ssl.SSLContext;
import java.net.URI;
import java.nio.file.Paths;

import static java.util.concurrent.TimeUnit.MILLISECONDS;


@EnableWebMvc
@EnableCaching
@EnableAutoConfiguration
@EnableMongoRepositories(basePackages = "com.marksandspencer.stacktest.repository")
@EnableMongoAuditing
@Configuration
public class ApplicationConfig {

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.wholesalePriceCollectionName}")
    private String wholesaleCollectionName;

    @Value("${mq.receive-timeout}")
    private long receiveTimeout;

    @Value("${price.endpoint}")
    private String endpoint;

    @Value("${price.x-api-key}")
    private String apiKey;

    @Value("${price.ssl.keystorePassword}")
    private String keystorePassword;

    @Value("${price.ssl.truststorePassword}")
    private String truststorePassword;

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public URI getEndpoint() {
        return URI.create(endpoint);
    }

    public void setApiKey(final String key) {
        this.apiKey = key;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public String getWholesaleCollectionName() {
        return wholesaleCollectionName;
    }

    public void setWholesaleCollectionName(final String wholesaleCollectionName) {
        this.wholesaleCollectionName = wholesaleCollectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    @Bean
    public SSLContext sslContext() throws Exception {
        String keystorePath = System.getenv("JAVAX_NET_SSL_KEYSTORE_PATH");
        String truststorePath = System.getenv("JAVAX_NET_SSL_TRUSTSTORE_PATH");
        var sslFactorBuilder = SSLFactory.builder();
        if (StringUtils.isNotBlank(keystorePath) && StringUtils.isNotBlank(keystorePassword)) {
            sslFactorBuilder.withIdentityMaterial(Paths.get(keystorePath), keystorePassword.toCharArray(), "jks");
        }
        sslFactorBuilder.withDefaultTrustMaterial();
        if (StringUtils.isNotBlank(truststorePath) && StringUtils.isNotBlank(truststorePassword)) {
            sslFactorBuilder.withTrustMaterial(Paths.get(truststorePath), truststorePassword.toCharArray(), "jks");
        }
        sslFactorBuilder.withProtocols("TLSv1.2");
        return sslFactorBuilder.build().getSslContext();
    }


    @Bean
    public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
        return MongoClientSettings
                .builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
                .applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
                .applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
                        databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
                .build();

    }

    @Bean
    public HttpUtils httpUtils() {
        return new HttpUtils();
    }


    @Bean
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return MongoClients.create(mongoClientSettings(databaseConfig));
    }
}

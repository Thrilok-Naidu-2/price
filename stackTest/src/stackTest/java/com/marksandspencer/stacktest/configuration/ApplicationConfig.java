package com.marksandspencer.stacktest.configuration;

import com.marksandspencer.stacktest.helper.HttpUtils;
import nl.altindag.ssl.SSLFactory;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.net.URI;
import java.util.Properties;
import javax.net.ssl.SSLContext;



@EnableAutoConfiguration
@EnableMongoRepositories(basePackages = "com.marksandspencer.stacktest.repository")
@EnableMongoAuditing
@Configuration
public class ApplicationConfig {

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${spring.data.mongodb.wholesalePriceCollectionName}")
    private String wholesaleCollectionName;

    @Value("${price.endpoint}")
    private String endpoint;

    @Value("${price.x-api-key}")
    private String apiKey;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServer;

    @Value("${spring.kafka.group}")
    private String groupId;

    @Value("${spring.kafka.properties.sasl.jaas.config}")
    private String jaasConfig;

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

    @Bean
    public HttpUtils httpUtils() {
        return new HttpUtils();
    }

    @Bean
    public SSLContext sslContext() {
        var sslFactorBuilder = SSLFactory.builder();
        sslFactorBuilder.withDefaultTrustMaterial();
        sslFactorBuilder.withProtocols("TLSv1.2");
        return sslFactorBuilder.build().getSslContext();
    }

    @Bean
    public  Consumer<String, String> createConsumer() {
        final Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 10000);
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 30000);
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "1");
        props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
        props.put(SaslConfigs.SASL_MECHANISM, "PLAIN");
        props.put(SaslConfigs.SASL_JAAS_CONFIG, jaasConfig);

        // Create the consumer using props.
        final Consumer<String, String> consumer = new KafkaConsumer<>(props);
        return consumer;
    }
}
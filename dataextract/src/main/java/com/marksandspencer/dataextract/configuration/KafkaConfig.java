package com.marksandspencer.dataextract.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.producer.maxrequest-size}")
    private String maxRequestSize;

    @Value("${spring.kafka.producer.acks}")
    private String acknowledgement;

    @Value("${spring.kafka.listener.concurrency}")
    private String concurrency;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.properties.security.protocol}")
    private String securityProtocol;

    @Value("${spring.kafka.properties.sasl.mechanism}")
    private String saslMechanism;

    @Value("${spring.kafka.properties.sasl.jaas.config}")
    private String jaasConfig;

    @Value("${spring.kafka.events-topic}")
    private String eventsTopic;

    @Value("${spring.kafka.producer.key-serializer:}")
    private String keySerializer;

    @Value("${spring.kafka.producer.value-serializer:}")
    private String valueSerializer;


    public String getEventsTopic() {
        return eventsTopic;
    }

    public String getMaxRequestSize() {
        return maxRequestSize;
    }

    public String getAcknowledgement() {
        return acknowledgement;
    }

    public String getConcurrency() {
        return concurrency;
    }

    public String getBootstrapServers() {
        return bootstrapServers;
    }

    public String getSecurityProtocol() {
        return securityProtocol;
    }

    public String getSaslMechanism() {
        return saslMechanism;
    }

    public String getJaasConfig() {
        return jaasConfig;
    }

    public String getKeySerializer() {
        return keySerializer;
    }

    public String getValueSerializer() {
        return valueSerializer;
    }
}
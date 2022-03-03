package com.marksandspencer.dataextract.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Value("${kafka.maxrequest-size}")
    private String maxRequestSize;

    @Value("${kafka.acks}")
    private String acknowledgement;

    @Value("${kafka.concurrency}")
    private String concurrency;

    @Value("${kafka.bootstrap-server}")
    private String bootstrapServer;

    @Value("${kafka.securityProtocol}")
    private String securityProtocol;

    @Value("${kafka.saslMechanism}")
    private String saslMechanism;

    @Value("${kafka.jaasConfig}")
    private String jaasConfig;

    @Value("${kafka.events-topic}")
    private String eventsTopic;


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

    public String getBootstrapServer() {
        return bootstrapServer;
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
}
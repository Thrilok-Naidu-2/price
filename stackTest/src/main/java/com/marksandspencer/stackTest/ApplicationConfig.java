package com.marksandspencer.stackTest;

import com.ibm.mq.jms.MQConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import org.hibernate.validator.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.core.JmsTemplate;

import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.validation.constraints.NotNull;
import java.net.URI;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "price")
public class ApplicationConfig {

    private static final String DEFAULT_BROKER_URL = "51.140.103.40";

    private static final String MQ_QUEUE = "MS_AZ.PRODPRC_CDF_I020.ERQ";

    private static final String MQ_QUEUE_MGR = "AZMQGW01";

    private static final String MQ_CHANNEL = "CONNECT.SVRCONN";

    @NotNull
    private String endpoint;

    @NotBlank
    private String apiKey;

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

    @Bean
    public ConnectionFactory connectionFactory() throws JMSException {
        final MQConnectionFactory connectionFactory = new MQConnectionFactory();
        connectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
        connectionFactory.setHostName(DEFAULT_BROKER_URL);
        connectionFactory.setPort(9414);
        connectionFactory.setChannel(MQ_CHANNEL);
        connectionFactory.setQueueManager(MQ_QUEUE_MGR);
        return connectionFactory;
    }

    @Bean
    public JmsTemplate jmsTemplate() throws JMSException {
        final JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(connectionFactory());
        template.setDefaultDestinationName(MQ_QUEUE);
        return template;
    }

}

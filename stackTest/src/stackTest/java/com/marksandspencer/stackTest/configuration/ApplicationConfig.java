package com.marksandspencer.stackTest.configuration;

import com.ibm.mq.jms.MQConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import com.marksandspencer.stackTest.helper.HttpUtils;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLContexts;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.hibernate.validator.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.core.JmsTemplate;

import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.net.ssl.SSLContext;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.security.KeyStore;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "price")
public class ApplicationConfig {

    private static final String FILENAME_KEYSTORE = "priceservice_keystore.jks";

    @Value("${keystore.password}")
    private String keystorePasswd;

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${mq.broker}")
    private String DEFAULT_BROKER_URL;

    @Value("${mq.queue}")
    private String MQ_QUEUE;

    @Value("${mq.queueManager}")
    private String MQ_QUEUE_MGR;

    @Value("${mq.channel}")
    private String MQ_CHANNEL;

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

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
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

    @Bean
    public HttpUtils httpUtils() {
        return new HttpUtils();
    }

    @Bean
    public SSLConnectionSocketFactory sslConnectionSocketFactory() {
        SSLConnectionSocketFactory sslsf = null;
        try {
            final KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            final URL keyStoreUrl = ApplicationConfig.class.getClassLoader().getResource(FILENAME_KEYSTORE);
            final InputStream keyStoreInput = new FileInputStream(new File(keyStoreUrl.getFile()));
            keyStore.load(keyStoreInput, keystorePasswd.toCharArray());
            // Trust own CA and all self-signed certs
            final SSLContext sslcontext = SSLContexts.custom()
                    .loadTrustMaterial(keyStore,
                            new TrustSelfSignedStrategy())
                    .build();
            sslsf = new SSLConnectionSocketFactory(
                    sslcontext,
                    null,
                    null,
                    SSLConnectionSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sslsf;
    }
}

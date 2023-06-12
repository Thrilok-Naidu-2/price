package com.marksandspencer.extractor.configuration;


//import org.apache.kafka.clients.CommonClientConfigs;
//import org.apache.kafka.clients.consumer.ConsumerConfig;
//import org.apache.kafka.common.config.SaslConfigs;
//import org.apache.kafka.common.serialization.StringDeserializer;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Profile;
//import org.springframework.kafka.annotation.EnableKafka;
//import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
//import org.springframework.kafka.config.KafkaListenerContainerFactory;
//import org.springframework.kafka.core.ConsumerFactory;
//import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
//import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
//
//
//import java.util.HashMap;
//import java.util.Map;
//
//import static org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL_IMMEDIATE;
//
//@Configuration
//@EnableKafka
//@Profile("!acceptanceTest & !test")
public class KafkaConfig {
//    @Value("${kafka.bootstrap-server}")
//    private String bootstrapServers;
//
//    @Value("${kafka.group}")
//    private String groupId;
//
//    @Value("${kafka.concurrency}")
//    private int concurrency;
//
//    @Value("${kafka.acks}")
//    private String acknowledgement;
//
//    @Value("${kafka.maxrequest-size}")
//    private String maxRequestSize;
//
//    @Value("${kafka.properties.security.protocol}")
//    private String securityProtocol;
//
//    @Value("${kafka.properties.sasl.mechanism}")
//    private String saslMechanism;
//
//    @Value("${kafka.properties.sasl.jaas.config}")
//    private String jaasConfig;
//
//    @Value("${kafka.consumer.auto-offset-reset}")
//    private String autoOffsetReset;
//
//    @Autowired
//    private KafkaProperties kafkaProperties;
//
//    @Bean
//    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, String>> kafkaListenerContainerFactory() {
//        final ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
//        factory.setConsumerFactory(consumerFactory());
//        factory.setConcurrency(concurrency);
//        factory.getContainerProperties().setPollTimeout(10000);
//        factory.getContainerProperties().setAckMode(MANUAL_IMMEDIATE);
//        factory.getContainerProperties().setSyncCommits(true);
//        return factory;
//    }
//
//    @Bean
//    public ConsumerFactory<String, String> consumerFactory() {
//        return new DefaultKafkaConsumerFactory(consumerConfigs());
//        //return new DefaultKafkaConsumerFactory(new KafkaCon);
//    }
//
//    @Bean
//    public Map<String, Object> consumerConfigs() {
//        final Map<String, Object> propsMap = new HashMap<>();
//        propsMap.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
//        propsMap.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
//        propsMap.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
//        propsMap.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
//        propsMap.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);
//        propsMap.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
//        propsMap.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 10000);
//        propsMap.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 10);
//        propsMap.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 30000);
//        propsMap.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, securityProtocol);
//        propsMap.put(SaslConfigs.SASL_MECHANISM, saslMechanism);
//        propsMap.put(SaslConfigs.SASL_JAAS_CONFIG, jaasConfig);
//        return propsMap;
//    }
//
//
//    /* Producer Config */
//    @Bean
//    public Map<String, Object> producerConfigs() {
//        Map<String, Object> props = new HashMap<>();
//        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
////        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
//        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
//        props.put(ProducerConfig.ACKS_CONFIG, acknowledgement);
//        props.put(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, maxRequestSize);
//        props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, securityProtocol);
//        props.put(SaslConfigs.SASL_MECHANISM, saslMechanism);
//        props.put(SaslConfigs.SASL_JAAS_CONFIG, jaasConfig);
//
//        return props;
//    }
//
//    @Bean
//    public Listener listener() {
//        return new Listener();
//    }
//
//    @Bean
//    public KafkaMessageSender kafkaMessageSender() {
//        return new KafkaMessageSender(new KafkaProducer<>(producerConfigs()));
//    }

}

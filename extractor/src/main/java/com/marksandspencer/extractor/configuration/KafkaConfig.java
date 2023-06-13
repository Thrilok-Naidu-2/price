package com.marksandspencer.extractor.configuration;

//import com.marksandspencer.extractor.kafka.KafkaMessageSender;
//import com.marksandspencer.extractor.kafka.Listener;
//import org.apache.kafka.clients.CommonClientConfigs;
//import org.apache.kafka.clients.consumer.ConsumerConfig;
//import org.apache.kafka.clients.producer.KafkaProducer;
//import org.apache.kafka.clients.producer.ProducerConfig;
//import org.apache.kafka.common.config.SaslConfigs;
//import org.apache.kafka.common.serialization.StringDeserializer;
//import org.apache.kafka.common.serialization.StringSerializer;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Profile;
//import org.springframework.kafka.annotation.EnableKafka;
//import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
//import org.springframework.kafka.config.KafkaListenerContainerFactory;
//import org.springframework.kafka.core.ConsumerFactory;
//import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
//import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
//import org.springframework.kafka.listener.ContainerProperties;
//import org.springframework.kafka.support.serializer.JsonSerializer;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Configuration
//@EnableKafka
//@Profile({"dev", "stage", "prod"})

public class KafkaConfig {

//    @Value("${kafka.bootstrap-server}")
//    private String bootstrapServers;
//
//    @Value("${kafka.group}")
//    private String groupId;
//
//    @Value("${kafka.max-poll-records}")
//    private String maxPollRecords;
//
//    @Value("${kafka.acks:all}")
//    private String acknowledgement;
//
//    @Value("${kafka.maxrequest-size:3145728}")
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
//    @Bean
//    KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, String>> kafkaListenerContainerFactory() {
//        final ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
//        factory.setConsumerFactory(consumerFactory());
//        factory.getContainerProperties().setPollTimeout(10000);
//        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
//        factory.getContainerProperties().setSyncCommits(true);
//        return factory;
//    }
//
//    @Bean
//    public ConsumerFactory<String, String> consumerFactory() {
//        return new DefaultKafkaConsumerFactory<>(consumerConfigs());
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
//        propsMap.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords);
//        propsMap.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, securityProtocol);
//        propsMap.put(SaslConfigs.SASL_MECHANISM, saslMechanism);
//        propsMap.put(SaslConfigs.SASL_JAAS_CONFIG, jaasConfig);
//        return propsMap;
//    }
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
//
//    }
//
//    @Bean
//    public KafkaMessageSender kafkaMessageSender() {
//        return new KafkaMessageSender(new KafkaProducer<>(producerConfigs()));
//    }
//
//    @Bean
//    public Listener listener() {
//        return new Listener();
//    }
}

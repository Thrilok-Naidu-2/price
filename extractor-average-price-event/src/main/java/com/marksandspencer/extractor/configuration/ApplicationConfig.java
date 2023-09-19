package com.marksandspencer.extractor.configuration;


import com.marksandspencer.extractor.domain.kafka.AveragePriceUpdateEventMessage;
import com.marksandspencer.extractorevents.handler.MessageHandler;
import com.marksandspencer.extractorevents.kafka.GenericListener;
import com.marksandspencer.extractorevents.kafka.domain.KafkaEventMessage;
import com.marksandspencer.extractorevents.parser.MessageParser;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(value = {"com.marksandspencer.extractor", "com.marksandspencer.utils.middleware"})
public class ApplicationConfig {

    /**
     * This is used in the Live Price persistence class when setting the name of the collection in the database.
     */
    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(final String collectionName) {
        this.collectionName = collectionName;
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }

    @Bean
    MessageHandler updateEventMessageHandler(MessageParser parser, KafkaEventMessage kafkaEventMessage) {
        return new MessageHandler(parser, kafkaEventMessage);
    }

    @Bean
    public KafkaEventMessage kafkaEventMessage() {
        return new AveragePriceUpdateEventMessage();
    }

    @Bean
    public String getString() {
        return new String();
    }


    //For testing purpose
    @Bean
    public GenericListener genericListener(MessageHandler updateEventMessageHandler) {
        return new GenericListener(updateEventMessageHandler);
    }
}

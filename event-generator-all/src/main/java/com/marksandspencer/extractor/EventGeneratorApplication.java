package com.marksandspencer.extractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableConfigurationProperties
@EnableKafka
public class EventGeneratorApplication {

    public static void main(final String[] args) {
        SpringApplication.run(EventGeneratorApplication.class, args);
    }
}
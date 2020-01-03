package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I2789Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class ParserConfig {

    @Value("#{'${kafka.topic.i2789}'.split(',')}")
    private List<String> i2789Topics;

    @Bean
    public Map<String, Class> messageClasses() {
        final Map<String, Class> messageClasses = new HashMap<>();
        i2789Topics.stream().forEach(topic -> messageClasses.put(topic, I2789Message.class));
        return messageClasses;
    }
}

package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.kafka.I2789Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class ParserConfig {

    @Value("#{'${spring.kafka.topic.i0020}'.split(',')}")
    private List<String> i0020Topics;

    @Value("#{'${spring.kafka.topic.i2789}'.split(',')}")
    private List<String> i2789Topics;

    @Value("#{'${spring.kafka.topic.i0165}'.split(',')}")
    private List<String> i0165Topics;

    @Value("#{'${spring.kafka.topic.i0036}'.split(',')}")
    private List<String> i0036Topics;

    @Bean
    public Map<String, Class> messageClasses() {
        final Map<String, Class> messageClasses = new HashMap<>();
        i0020Topics.stream().forEach(topic -> messageClasses.put(topic, I0020Message.class));
        i2789Topics.stream().forEach(topic -> messageClasses.put(topic, I2789Message.class));
        i0165Topics.stream().forEach(topic -> messageClasses.put(topic, I0165Message.class));
        i0036Topics.stream().forEach(topic -> messageClasses.put(topic, I0036Message.class));
        return messageClasses;
    }
}

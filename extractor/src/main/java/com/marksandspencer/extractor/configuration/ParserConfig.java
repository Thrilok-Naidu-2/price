package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class ParserConfig {

    @Value("${kafka.topic.i0020}")
    private String i0020Topic;

    @Value("${kafka.topic.i0165}")
    private String i0165Topic;

    @Value("${kafka.topic.i0036}")
    private String i0036Topic;

    @Bean
    public Map<String, Class> messageClasses() {
        final Map<String, Class> messageClasses = new HashMap<>();
        messageClasses.put(i0020Topic, I0020Message.class);
        messageClasses.put(i0165Topic, I0165Message.class);
        messageClasses.put(i0036Topic, I0036Message.class);

        return messageClasses;
    }
}

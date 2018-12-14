package com.marksandspencer.extractor.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class KafkaTopics {

    @Value("${kafka.listeningInterface}")
    private String listeningInterface;

    @Value("#{'${kafka.topic.i0020}'.split(',')}")
    private List<String> i0020;

    @Value("#{'${kafka.topic.i0165}'.split(',')}")
    private List<String> i0165;

    @Value("#{'${kafka.topic.i0036}'.split(',')}")
    private List<String> i0036;

    @Value("#{'${kafka.test_listeningInterfaces}'.split(',')}")
    private List<String> test_listeningInterfaces;


    public  List<String> getTopics() {
        List<String> topics = new ArrayList<>();
        Map<String, List<String>> topicMap = new HashMap<>();
        topicMap.put("i0020", i0020);
        topicMap.put("i0165", i0165);
        topicMap.put("i0036", i0036);
        if (test_listeningInterfaces != null && !test_listeningInterfaces.isEmpty()) {
            test_listeningInterfaces.stream().forEach(k -> topics.addAll(topicMap.get(k)));
        } else {
            topics.addAll(topicMap.get(listeningInterface));
        }
        return topics;
    }

}

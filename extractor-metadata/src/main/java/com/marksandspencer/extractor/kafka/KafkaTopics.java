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

    @Value("#{'${kafka.topic.i2789}'.split(',')}")
    private List<String> i2789;

    public List<String> getI2789() {
        return i2789;
    }

    public void setI2789(List<String> i2789) {
        this.i2789 = i2789;
    }

    public  List<String> getTopics() {
        List<String> topics = new ArrayList<>();
        Map<String, List<String>> topicMap = new HashMap<>();
        topicMap.put("i2789", getI2789());
        topics.addAll(topicMap.get(listeningInterface));
        return topics;
    }

}

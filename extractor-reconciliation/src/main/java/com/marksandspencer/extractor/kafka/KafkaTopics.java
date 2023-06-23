package com.marksandspencer.extractor.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class KafkaTopics {

    @Value("${spring.kafka.listeningInterface}")
    private String listeningInterface;

    @Value("#{'${spring.kafka.topic.i0020}'.split(',')}")
    private List<String> i0020;

    @Value("#{'${spring.kafka.topic.i0165}'.split(',')}")
    private List<String> i0165;

    @Value("#{'${spring.kafka.topic.i0036}'.split(',')}")
    private List<String> i0036;

    public List<String> getI0020() {
        return i0020;
    }

    public void setI0020(List<String> i0020) {
        this.i0020 = i0020;
    }

    public List<String> getI0165() {
        return i0165;
    }

    public void setI0165(List<String> i0165) {
        this.i0165 = i0165;
    }

    public List<String> getI0036() {
        return i0036;
    }

    public void setI0036(List<String> i0036) {
        this.i0036 = i0036;
    }

    public  List<String> getTopics() {
        List<String> topics = new ArrayList<>();
        Map<String, List<String>> topicMap = new HashMap<>();
        topicMap.put("i0020", getI0020());
        topicMap.put("i0165", getI0165());
        topicMap.put("i0036", getI0036());
        topics.addAll(topicMap.get(listeningInterface));
        return topics;
    }

}

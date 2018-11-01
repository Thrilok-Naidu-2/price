package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.KafkaMessageHandler;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.support.Acknowledgment;

import java.util.concurrent.CountDownLatch;

public class Listener {

    @Value("${kafka.group}")
    private String groupId;

    @Value("${kafka.topic}")
    private String[] allTopics;

    @Autowired
    private KafkaMessageHandler kafkaMessageHandler;

    @Autowired
    private KafkaListenerEndpointRegistry listener;

    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    public CountDownLatch getLatch() {
        return latch;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            logger.info("Listener try line1");
            Set<String> ids = kafkaListenerEndpointRegistry.getListenerContainerIds();
            Object[] grpIds = kafkaListenerEndpointRegistry.getListenerContainerIds().toArray() ;
            String grpId = grpIds[0].toString();
            logger.info("grpId=="+grpId);

        //    kafkaListenerEndpointRegistry.getListenerContainer(grpId).pause();
          //  pauseIfRequired(allTopics[0]);
            logger.info("kafkaListenerEndpointRegistry.getListenerContainer(grpId)=="+kafkaListenerEndpointRegistry.getListenerContainer(grpId));
            listener.getListenerContainer(grpId).pause();
            kafkaMessageHandler.process(record);
           // latch.countDown();
           // kafkaListenerEndpointRegistry.getListenerContainer(grpId).resume();
            //resumeIfPaused(allTopics[0]);

            if (listener.getListenerContainer(grpId).isPauseRequested()) {
                logger.info("waiting to resume topic: " + allTopics[0] + ", listener key: " + grpId);
                // wait while the condition to resume is fulfilled
                logger.info("resuming topic: " + allTopics[0] + ", listener key: " + grpId);
                listener.getListenerContainer(grpId).resume();
                logger.info("topic resumed: " + allTopics[0] + ", listener key: " + grpId);
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
        } finally {
            MDC.clear();


        }
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    @Autowired
    private Map<String, Set<String>> getTopicListenerMap(){
        List<String> ids = new ArrayList<>(listener.getListenerContainerIds());
        Map<String, Set<String>> topicListenerMap = new HashMap<>();
        for(String topic: allTopics){
            topicListenerMap.put(topic, new HashSet<>());
        }
        for(String key: ids){
            for (String topic : listener.getListenerContainer(key).getContainerProperties().getTopics()){
                topicListenerMap.get(topic).add(key);
            }
        }
        return topicListenerMap;
    }

    private void pauseIfRequired(String topic){
        try{
            logger.info("pausing topic: "+topic);
                for(String listenerKey: getTopicListenerMap().get(topic)){
                    listener.getListenerContainer(listenerKey).pause();
                }
            logger.info("topic paused: "+topic);

        } catch (Exception e){
            logger.error("", e);
        }
    }

    private void resumeIfPaused(String topic){
        try {
            for (String listenerKey : getTopicListenerMap().get(topic)) {
                logger.info("topic: "+topic+", containerPauseRequested: "+listener.getListenerContainer(listenerKey).isPauseRequested());
                if (listener.getListenerContainer(listenerKey).isPauseRequested()) {
                    logger.info("waiting to resume topic: " + topic + ", listener key: " + listenerKey);
                    // wait while the condition to resume is fulfilled
                    logger.info("resuming topic: " + topic + ", listener key: " + listenerKey);
                    listener.getListenerContainer(listenerKey).resume();
                    logger.info("topic resumed: " + topic + ", listener key: " + listenerKey);
                }
            }
        } catch (Exception e){
            logger.error("", e);
        }
    }

}

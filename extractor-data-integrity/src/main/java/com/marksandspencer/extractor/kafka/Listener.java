package com.marksandspencer.extractor.kafka;


import com.marksandspencer.extractor.handler.KafkaMessageHandler;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;

import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class Listener {

   /* @Autowired
    private KafkaMessageHandler kafkaMessageHandler;*/

    private KafkaMessageHandler kafkaMessageHandler;
    @Autowired
    public Listener(final KafkaMessageHandler kafkaMessageHandler) {
        this.kafkaMessageHandler = kafkaMessageHandler;
    }

    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    @Value("${kafka.topic}")
    private String[] allTopics;

    @Autowired
    private KafkaListenerEndpointRegistry listener;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment, Consumer<?, ?> consumer) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            //Creating new thread to process the message
            System.out.println("...........................try");
            System.out.println(".......................Future....1");
            System.out.println("...................consumer.assignment()  " + consumer.assignment());
            consumer.pause(consumer.assignment()); // pause the consumer before processing
            Future future = executor.submit(() -> {
                System.out.println(".......................paused..processing..2");
                kafkaMessageHandler.process(record);
                System.out.println(".......................processed....3");
            });
            // until the message is not processed keep the connection alive by calling poll
            while (!future.isDone()) {
                System.out.println(".......................while....loop");
                consumer.poll(1000);

            }
            System.out.println(".......................consumer.paused()...." + consumer.paused());
            System.out.println(".......................consumer.assignment()...." + consumer.assignment());
            consumer.resume(consumer.paused()); // resume consumer
            System.out.println(".......................resumed");
            consumer.commitSync();
            acknowledgment.acknowledge();
            System.out.println(".......................commitSync....5");
            latch.countDown();
        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
            System.out.println(".......................exception....1");

        } finally {
            MDC.clear();
            executor.shutdown();
            System.out.println(".......................final....1");
        }
    }
}


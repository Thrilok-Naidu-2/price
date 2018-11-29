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
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

public class Listener {

    @Autowired
    private KafkaMessageHandler kafkaMessageHandler;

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
            Future future = executor.submit(() -> {
                consumer.pause(consumer.assignment()); // pause the consumer before processing
                kafkaMessageHandler.process(record);
                consumer.resume(consumer.assignment()); // resume consumer
                //consumer.commitSync();
                acknowledgment.acknowledge();
            });
            // until the message is not processed keep the connection alive by calling poll
            while (!future.isDone()) {
                consumer.poll(1000);
                Thread.sleep(1000);
            }

        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
        } finally {
            MDC.clear();
            executor.shutdown();
            latch.countDown();
        }
    }

}

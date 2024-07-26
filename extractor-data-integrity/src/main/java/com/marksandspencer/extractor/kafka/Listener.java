package com.marksandspencer.extractor.kafka;


import com.marksandspencer.extractor.handler.KafkaMessageHandler;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Service
public class Listener {


    private KafkaMessageHandler kafkaMessageHandler;

    @Autowired
    public Listener(final KafkaMessageHandler kafkaMessageHandler) {
        this.kafkaMessageHandler = kafkaMessageHandler;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(id = "${kafka.group}", topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> i0882Record, Acknowledgment acknowledgment, Consumer<?, ?> consumer) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {

            // pause the consumer before processing
            consumer.pause(consumer.assignment());

            //Creating new thread to process the message
            Future<?> future = executor.submit(() -> {
                kafkaMessageHandler.process(i0882Record);
            });

            // until the message is not processed keep the connection alive by calling poll
            while (!future.isDone()) {
                Thread.sleep(1000);
                consumer.poll(Duration.ofMillis(1000));
            }
            consumer.resume(consumer.paused()); // resume consumer
            consumer.commitSync();
            latch.countDown();
        } catch (Exception e) {
            logger.error("Listener could not process message.", e);
            Thread.currentThread().interrupt();
        } finally {
            MDC.clear();
            executor.shutdown();
        }
    }
}


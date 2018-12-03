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
            System.out.println("...........................try");
            Future future = executor.submit(() -> {
                System.out.println(".......................Future....1");
                System.out.println("...................consumer.assignment()  "+consumer.assignment());
                consumer.pause(consumer.assignment()); // pause the consumer before processing
                System.out.println(".......................Future....2");
                kafkaMessageHandler.process(record);
                System.out.println(".......................Future....3");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                consumer.resume(consumer.assignment()); // resume consumer
                System.out.println(".......................Future....4");
                consumer.commitSync();
                acknowledgment.acknowledge();
                System.out.println(".......................Future....5");


            });
            // until the message is not processed keep the connection alive by calling poll
            while (!future.isDone()) {
                System.out.println(".......................while....loop");
                consumer.poll(1000);
                Thread.sleep(1000);
            }
            latch.countDown();
        }  catch (InterruptedException e) {

        }
        catch (Exception e) {
            logger.error("Listener could not process message.", e);
            System.out.println(".......................exception....1");

        }
        finally {
            MDC.clear();
            executor.shutdown();

            System.out.println(".......................final....1");
        }
    }
}


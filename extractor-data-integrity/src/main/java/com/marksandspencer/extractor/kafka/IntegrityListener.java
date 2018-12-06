package com.marksandspencer.extractor.kafka;


import com.marksandspencer.extractor.handler.KafkaMessageHandler;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;

//@Component
public class IntegrityListener {

    /*@Autowired
    private KafkaMessageHandler kafkaMessageHandler;

    @Value("${kafka.bootstrap-server}")
    private String bootstrapServers;

    @Value("${kafka.group}")
    private String groupId;

    @Value("${kafka.concurrency}")
    private int concurrency;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int timeout;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @EventListener(ApplicationReadyEvent.class)
    public void doSomethingAfterStartup() {
        System.out.println("hello world, I have just started up");

        String topicName = topic;
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, timeout);
        KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);

        //Kafka Consumer subscribes list of topics here.
        consumer.subscribe(Arrays.asList(topicName));
        listenToTopic(consumer);

    }

    @Async
    private void listenToTopic( KafkaConsumer<String, String> consumer) {
        while (true) {
            try {
                Set<TopicPartition> pausedtopics = consumer.paused();
                System.out.println("b4 pausedtopics " + pausedtopics);
                ConsumerRecords<String, String> records = consumer.poll(Long.MAX_VALUE);

                consumer.pause(consumer.assignment());
                System.out.println("after pausedtopics " + consumer.paused());
                ExecutorService executor = Executors.newSingleThreadExecutor();
                for (ConsumerRecord<String, String> record : records) {
                    System.out.println(record.offset() + ": " + record.value());
                    Future future = executor.submit(() -> {
                        //Proces
                        kafkaMessageHandler.process(record);
                    });

                    while (!future.isDone()) {
                        System.out.println(".......................while....loop");
                        consumer.poll(1000);
                    }
                }

                System.out.println("b4 resume pausedtopics " + consumer.paused());

                consumer.resume(consumer.assignment());

                System.out.println("after resume pausedtopics " + consumer.paused());

                consumer.commitSync();

                executor.shutdown();

            } catch (Exception e) {
                System.out.println("Exception *********************************" + e);
            } finally {
                System.out.println(".......................final....1");
            }
        }

    }
*/

    }

   /* @PostConstruct
    public void listener() {

        String topicName = topic;
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, timeout);
        KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);

        //Kafka Consumer subscribes list of topics here.
        consumer.subscribe(Arrays.asList(topicName));

        while (true) {
            try {
                Set<TopicPartition> pausedtopics = consumer.paused();
                System.out.println("b4 pausedtopics " + pausedtopics);
                ConsumerRecords<String, String> records = consumer.poll(Long.MAX_VALUE);

                consumer.pause(consumer.assignment());

                System.out.println("after pausedtopics " +  consumer.paused());
                ExecutorService executor = Executors.newSingleThreadExecutor();
                for (ConsumerRecord<String, String> record : records) {
                    System.out.println(record.offset() + ": " + record.value());
                    Future future = executor.submit(() -> {
                        // Process
                        kafkaMessageHandler.process(record);
                    });

                    while (!future.isDone()) {
                        System.out.println(".......................while....loop");
                        consumer.poll(1000);
                    }
                }

                System.out.println("b4 resume pausedtopics " +  consumer.paused());

                consumer.resume(consumer.assignment());

                System.out.println("after resume pausedtopics " +  consumer.paused());

                consumer.commitSync();

                executor.shutdown();

            } catch (Exception e) {
                System.out.println("Exception *********************************" + e);
            } finally {
                System.out.println(".......................final....1");
            }
        }

    }*/


package com.marksandspencer.price.kafka;

import com.marksandspencer.price.domain.event.Event;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

//@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.retries}")
    private String retries;

    @Value("${kafka.waitTime}")
    private String waitTime;

    private final KafkaProducer kafkaProducer;

    private ThreadLocal<Integer> noOfRetries = new ThreadLocal<Integer>() {
        protected Integer initialValue() {
            return new Integer(0);
        }
    };

    @Autowired
    public KafkaMessageSender(final KafkaProducer kafkaProducer) {
        this.kafkaProducer = kafkaProducer;
    }

    public Event sendMessage(final Event event) throws Exception {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", event, topic);
            Future<RecordMetadata> record = kafkaProducer.send(new ProducerRecord(topic, event));
            RecordMetadata messageMetaData = record.get(10L, TimeUnit.SECONDS);
            logger.info("Recording partition:" + messageMetaData.partition() + ", offset: " + messageMetaData.offset() + " , topic:" + messageMetaData.topic());
            kafkaProducer.flush();
            noOfRetries.set(0);
            logger.info("Kafka processing successfull");
            return event;
        } catch (Exception exception) {
            if ((int) noOfRetries.get() <= Integer.parseInt(retries)) {
                logger.info("Kafka retrying to push event, Retry attempt : " + (int) noOfRetries.get() );
                Thread.sleep(Long.parseLong(waitTime));
                noOfRetries.set((int) noOfRetries.get() + 1);
                sendMessage(event);
            } else {
                throw exception;
            }
            return null;
        }
    }
}

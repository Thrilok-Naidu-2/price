package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.kafka.A11Report;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.processor.TprDeletionProcessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

    public KafkaMessageParser kafkaMessageParser;

    public TprDeletionProcessor tprDeletionProcessor;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageHandler(final KafkaMessageParser kafkaMessageParser, TprDeletionProcessor tprDeletionProcessor) {
        this.kafkaMessageParser = kafkaMessageParser;
        this.tprDeletionProcessor = tprDeletionProcessor;
    }

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            A11Report a11Report = kafkaMessageParser.unmarshal(consumerRecord);
            tprDeletionProcessor.deleteTprForStoreLevelPrice(a11Report);
        } catch (Exception e) {
            logger.warn("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }
}

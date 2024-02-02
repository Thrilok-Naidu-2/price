package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.exception.ExceptionConstants;
import com.marksandspencer.extractor.exception.KafkaException;
import com.marksandspencer.extractor.parser.GenericPriceParser;
import com.marksandspencer.extractor.parser.PriceParserFactory;
import com.marksandspencer.extractor.unmarshaller.PriceMessageUnmarshaller;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class PriceMessageProcessor {

    @Autowired
    private PriceMessageUnmarshaller unmarshaller;

    @Autowired
    private PriceUpdateProcessor priceUpdateProcessor;

    @Autowired
    private PriceParserFactory priceParserFactory;


    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    public PriceMessageProcessor(PriceMessageUnmarshaller unmarshaller, PriceUpdateProcessor priceUpdateProcessor, PriceParserFactory priceParserFactory) {
        this.unmarshaller = unmarshaller;
        this.priceUpdateProcessor = priceUpdateProcessor;
    }

    public void processMessage(final ConsumerRecord<?, ?> priceRecord) {
        try {
            PriceMessage message = getMessage(priceRecord);
            PriceReconciliationData priceReconciliationData;
            logMessageIdAndIDocNumber(message);
            priceReconciliationData = generateReconDataFromMessage(message, priceRecord.topic(), priceRecord.offset());
            priceUpdateProcessor.saveReconciliationData(priceReconciliationData);


        } catch (Exception exception) {
            logger.warn("Failed to read message from Kafka");
            logger.error("Exception:", exception);
            throw new KafkaException("Failed to read message from Kafka", ExceptionConstants.KAFKA_READ_ERROR);
        } finally {
            MDC.clear();
        }
    }

    public PriceMessage getMessage(final ConsumerRecord<?, ?> priceRecord) {
        PriceMessage message = null;
        MDC.put("transactionId", UUID.randomUUID().toString());
        MDC.put("offset", Objects.toString(Long.valueOf(priceRecord.offset())));
        MDC.put("topic", priceRecord.topic());

        logger.info("Reading message from Kafka");
        final String xmlMessage = (String) priceRecord.value();
        message = unmarshaller.unmarshal(xmlMessage, priceRecord.topic());
        logger.info("Message successfully read from Kafka");

        return message;
    }

    private void logMessageIdAndIDocNumber(final PriceMessage message) {
        String messageId = message.getMessageId();
        if (messageId.isEmpty()) {
            logger.warn("Parsing message. No Message ID found");
        } else {
            MDC.put("messageId", messageId);
            logger.info("Parsing message");
        }
        String iDocNumber = message.getIdocNumber() ;
        if (null != iDocNumber && ! iDocNumber.isEmpty()) {
            MDC.put("iDocNumber", iDocNumber);
        } else {
            logger.warn("Parsing message. No IDoc number found");
        }
    }

    private PriceReconciliationData generateReconDataFromMessage(final PriceMessage message, final String topic, long offset) {
        try {
            final GenericPriceParser parser = priceParserFactory.getParser(topic);
            return  parser.parse(message, topic, offset);
        } catch (Exception exception) {
            throw new RuntimeException("Unsuccessfully parsed message", exception);
        }
    }
}

package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.Price;
import com.marksandspencer.extractor.domain.kafka.RawPriceEvent;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {
    private KafkaMessageParser kafkaMessageParser;

    private EventCreationHandler eventCreationHandler;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageHandler(final KafkaMessageParser kafkaMessageParser, EventCreationHandler eventCreationHandler) {
        this.kafkaMessageParser = kafkaMessageParser;
        this.eventCreationHandler = eventCreationHandler;
    }

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            RawPriceEvent rawPriceEvent = kafkaMessageParser.unmarshalProductMessage(record);
            logger.info("Message Parsed successfully.");
            process(rawPriceEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    public void process(final RawPriceEvent message) {
        Price price = message.getFullDocument();
        logWithMessageId(price);
        logWithIDocNumber(price);
        logger.info("Processing message.");
        eventCreationHandler.process(message);
    }

    private void logWithMessageId(final Price price) {
        //TODO
//        String messageId = price.get();
//        MDC.put("messageId", messageId);

    }

    private void logWithIDocNumber(final Price price) {
        //TODO
//        String iDocNum = price.getSourceTransactionId();
//        MDC.put("idocNumber", iDocNum);

    }
}

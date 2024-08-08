package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.helper.price.ParserUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

    private KafkaMessageParser kafkaMessageParser;


    private DataIntegrityHandler dataIntegrityHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public KafkaMessageHandler(KafkaMessageParser kafkaMessageParser, DataIntegrityHandler dataIntegrityHandler) {
        this.kafkaMessageParser = kafkaMessageParser;
        this.dataIntegrityHandler = dataIntegrityHandler;
    }

    public void process(final ConsumerRecord<?, ?> i0882Record) {
        try {
            I0882Message i0882Message = kafkaMessageParser.unmarshal(i0882Record);
            logger.info("Message Parsed successfully.");
            process(i0882Message);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    public void process(final I0882Message message) {
        logWithMessageId(message);
        logWithIDocNumber(message);
        logger.info("Processing message.");
        dataIntegrityHandler.processMessage(message);
    }

    private void logWithMessageId(final I0882Message i0882Message) {
        if (i0882Message != null && i0882Message.getHeader() != null) {
            String messageId = i0882Message.getHeader().getMessageId();
            MDC.put("messageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

    private void logWithIDocNumber(final I0882Message i0882Message) {
        String idocNum = ParserUtils.getMessageIDocNumber(i0882Message);
        if (idocNum != null) {
            MDC.put("idocNumber", idocNum);
        } else {
            logger.warn("No idocNumber found for message");
        }
    }
}

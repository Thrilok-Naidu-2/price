package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.exception.ExceptionConstants;
import com.marksandspencer.extractor.exception.KafkaException;
import com.marksandspencer.extractor.exception.PriceHandlerException;
import com.marksandspencer.extractor.parser.BaseGenericPriceParser;
import com.marksandspencer.extractor.parser.GenericPriceParser;
import com.marksandspencer.extractor.parser.PriceParserFactory;
import com.marksandspencer.extractor.unmarshaller.PriceMessageUnmarshaller;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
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

    @Autowired
    private ProcessorUtils processorUtils;

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    public PriceMessageProcessor(PriceMessageUnmarshaller unmarshaller, PriceUpdateProcessor priceUpdateProcessor, PriceParserFactory priceParserFactory, ProcessorUtils processorUtils) {
        this.unmarshaller = unmarshaller;
        this.priceUpdateProcessor = priceUpdateProcessor;
        this.priceParserFactory = priceParserFactory;
        this.processorUtils = processorUtils;
    }

    public void processMessage(final ConsumerRecord<?, ?> record) {
        try {
            BasePriceMessage message = getMessage(record);

            logMessageIdAndIDocNumber(message);

            if (processorUtils.isPriceListToExclude(message)) {
                List<Price> priceList = generatePriceListFromMessage(message, record.topic());

                priceUpdateProcessor.processPriceList(priceList, message.getMessageId(), message.getIdocNumber());
            } else {
                logger.warn(record.topic() + " : is a filtered topic and the message doesn't contain allowed price list");
            }

        } catch (Exception exception) {
            logger.warn("Failed to read message from Kafka");
            logger.error("Exception:", exception);
            throw new KafkaException("Failed to read message from Kafka", exception, ExceptionConstants.KAFKA_READ_ERROR);
        } finally {
            MDC.clear();
        }
    }

    public BasePriceMessage getMessage(final ConsumerRecord<?, ?> record) throws PriceHandlerException {
        try {
            BasePriceMessage message = null;
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(Long.valueOf(record.offset())));
            MDC.put("topic", record.topic());

            logger.info("Reading message from Kafka");
            final String inputMessage = (String) record.value();
            message = unmarshaller.unmarshal(inputMessage, record.topic());
            logger.info("Message successfully read from Kafka");

            return message;
        } catch (Exception e) {
            throw new PriceHandlerException("Message unsuccessfully read from Kafka due to invalid json.", e);
        }
    }

    private void logMessageIdAndIDocNumber(final BasePriceMessage message) {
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

    private List<Price> generatePriceListFromMessage(final BasePriceMessage message, final String topic) {
        List<Price> priceList = Collections.emptyList();
        try {
            final BaseGenericPriceParser parser = priceParserFactory.getParser(topic);
            priceList = parser.parse(message);
            logger.info("Successfully parsed message");
        } catch (Exception exception) {
            logger.error("Unsuccessfully parsed message", exception);
            throw new RuntimeException("Unsuccessfully parsed message", exception);
        }
        return priceList;
    }
}

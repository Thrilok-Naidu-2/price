package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.exception.ExceptionConstants;
import com.marksandspencer.extractor.exception.KafkaException;
import com.marksandspencer.extractor.exception.PriceHandlerException;
import com.marksandspencer.extractor.exception.PriceRuntimeExtractorException;
import com.marksandspencer.extractor.parser.BaseGenericPriceParser;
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

    public void processMessage(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            BasePriceMessage message = getMessage(consumerRecord);

            logMessageIdAndIDocNumber(message);

            if (processorUtils.isPriceListToExclude(message)) {
                List<Price> priceList = generatePriceListFromMessage(message, consumerRecord.topic(), consumerRecord.offset());

                priceUpdateProcessor.processPriceList(priceList, message.getMessageId(), message.getIdocNumber());
            } else {
                if (logger.isWarnEnabled()) {
                    logger.warn("{} : is a filtered topic and the message doesn't contain allowed price list", consumerRecord.topic());
                }
            }
        } catch (Exception exception) {
            logger.warn("Failed to read message from Kafka");

            throw new KafkaException("Failed to read message from Kafka", exception, ExceptionConstants.KAFKA_READ_ERROR);
        } finally {
            MDC.clear();
        }
    }

    public BasePriceMessage getMessage(final ConsumerRecord<?, ?> consumerRecord) throws PriceHandlerException {
        try {
            BasePriceMessage message = null;
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(Long.valueOf(consumerRecord.offset())));
            MDC.put("topic", consumerRecord.topic());

            logger.info("Reading message from Kafka");
            final String inputMessage = (String) consumerRecord.value();
            message = unmarshaller.unmarshal(inputMessage, consumerRecord.topic());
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

    private List<Price> generatePriceListFromMessage(final BasePriceMessage message, final String topic, long offset) {
        List<Price> priceList = Collections.emptyList();
        try {
            final BaseGenericPriceParser parser = priceParserFactory.getParser(topic);
            priceList = parser.parse(message, topic, offset);
            logger.info("Successfully parsed message");
        } catch (Exception exception) {
            throw new PriceRuntimeExtractorException("Unsuccessfully parsed message", exception);
        }
        return priceList;
    }
}

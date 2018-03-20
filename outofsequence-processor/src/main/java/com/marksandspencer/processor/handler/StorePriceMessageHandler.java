package com.marksandspencer.processor.handler;


import com.marksandspencer.processor.domain.kafka.I0165Message;
import com.marksandspencer.processor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.parser.I0165Parser;
import com.marksandspencer.processor.parser.StorePriceExtractor;
import com.marksandspencer.processor.repository.OutOfSequenceOffsetRepository;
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
public class StorePriceMessageHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private I0165Parser i0165Parser;

	@Autowired
	private StorePriceExtractor storePriceExtractor;

	@Autowired
	private PriceMessageUpdateHandler storePriceMessageUpdateHandler;

    @Autowired
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

	public void processMessage(final ConsumerRecord<?, ?> record) {
		try {
            String offset = Objects.toString(Long.valueOf(record.offset()));

            OutOfSequenceOffset outOfSequenceOffset = outOfSequenceOffsetRepository.findOne(record.topic());
            List<String> offsetList = outOfSequenceOffset.getOffset();
            if (offsetList.contains(offset)) {
                I0165Message i0165Message = getI0165Message(record);

                logMessageId(i0165Message);

                List<Price> priceList = generatePriceFromI0165Message(i0165Message);
                storePriceMessageUpdateHandler.processPrice(priceList, getMessageId(i0165Message), record.topic(), Long.valueOf(record.offset()).toString());
                offsetList.remove(offset);
                outOfSequenceOffset.setOffset(offsetList);
                outOfSequenceOffsetRepository.save(outOfSequenceOffset);
            } else {
                //TODO
                logger.info("Not an out of sequence message");
            }
		} finally {
			MDC.clear();
		}
	}

	private I0165Message getI0165Message(final ConsumerRecord<?, ?> record) {
		I0165Message i0165Message = null;
		try {
			MDC.put("transactionId", UUID.randomUUID().toString());
			MDC.put("offset", Objects.toString(Long.valueOf(record.offset())));
			MDC.put("topic", record.topic());

			logger.info("Reading message from Kafka");
			String xmlMessage = (String) record.value();
			i0165Message = i0165Parser.parse(xmlMessage);
			logger.info("Message successfully read from Kafka");
		} catch (Exception exception) {
			logger.error("Message unsuccessfully read from Kafka", exception);
			throw new RuntimeException("Message unsuccessfully read from Kafka", exception);
		}
		return i0165Message;
	}

    private void logMessageId(I0165Message i0165Message) {
        String messageId = getMessageId(i0165Message);
        if (messageId.isEmpty()) {
            logger.info("Parsing message. No Message ID found");
        } else {
            MDC.put("messageId", messageId);
            logger.info("Parsing message");
        }

    }

    private String getMessageId(final I0165Message i0165Message) {
        String messageId = "";

        if (i0165Message != null && i0165Message.getHeader() != null) {
            messageId = i0165Message.getHeader().getMessageId();

        }
        return messageId;
    }

	private List<Price> generatePriceFromI0165Message(I0165Message i0165Message) {
		List<Price> priceList = Collections.emptyList();
		try {
			priceList = storePriceExtractor.parse(i0165Message);
			logger.info("Successfully parsed message");
		} catch (Exception exception) {
			logger.error("Unsuccessfully parsed message", exception);
			throw new RuntimeException("Unsuccessfully parsed message", exception);
		}
		return priceList;
	}

}
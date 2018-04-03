package com.marksandspencer.processor.handler;

import com.marksandspencer.processor.domain.kafka.I0020Message;
import com.marksandspencer.processor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.parser.I0020Parser;
import com.marksandspencer.processor.parser.PriceExtractor;
import com.marksandspencer.processor.repository.OutOfSequenceOffsetRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Collections;
import java.util.UUID;

@Component
public class PriceMessageHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private I0020Parser i0020Parser;

	@Autowired
	private PriceExtractor priceExtractor;

    /*Modified for out of sequence processing */

    @Autowired
	private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

	@Autowired
	private PriceMessageUpdateHandler priceMessageUpdateHandler;

	public void processMessage(final ConsumerRecord<?, ?> record) {
		try {
            /*Modified for out of sequence processing */

            String offset = Objects.toString(Long.valueOf(record.offset()));

			OutOfSequenceOffset outOfSequenceOffset = outOfSequenceOffsetRepository.findOne(record.topic());
			List<String> offsetList = outOfSequenceOffset.getOffset();
			if (offsetList.contains(offset)) {
				I0020Message i0020Message = getI0020Message(record);

				logMessageId(i0020Message);

				List<Price> priceList = generatePriceFromI0020Message(i0020Message);

				priceMessageUpdateHandler.processPrice(priceList, getMessageId(i0020Message), record.topic(), Long.valueOf(record.offset()).toString());
                offsetList.remove(offset);
                outOfSequenceOffset.setOffset(offsetList);
                outOfSequenceOffsetRepository.save(outOfSequenceOffset);

			}
//			else {
//			    logger.info("Not processing as it is not an out of sequence message.");
//            }

		} finally {
			MDC.clear();
		}
	}

	private I0020Message getI0020Message(final ConsumerRecord<?, ?> record) {
		I0020Message i0020Message = null;
		try {
			MDC.put("transactionId", UUID.randomUUID().toString());
			MDC.put("offset", Objects.toString(Long.valueOf(record.offset())));
			MDC.put("topic", record.topic());

			logger.info("Reading message from Kafka");
			String xmlMessage = (String) record.value();
			i0020Message = i0020Parser.parse(xmlMessage);
			logger.info("Message successfully read from Kafka");
		} catch (Exception exception) {
			logger.error("Message unsuccessfully read from Kafka", exception);
			throw new RuntimeException("Message unsuccessfully read from Kafka", exception);
		}
		return i0020Message;
	}

    private void logMessageId(I0020Message i0020Message) {
        String messageId = getMessageId(i0020Message);
        if (messageId.isEmpty()) {
            logger.info("Parsing message. No Message ID found");
        } else {
            MDC.put("messageId", messageId);
            logger.info("Parsing message");
        }

    }

    private String getMessageId(final I0020Message i0020Message) {
        String messageId = "";

        if (i0020Message != null && i0020Message.getHeader() != null) {
            messageId = i0020Message.getHeader().getMessageId();

        }
        return messageId;
    }

	private List<Price> generatePriceFromI0020Message(I0020Message i0020Message) {
		List<Price> priceList = Collections.emptyList();
		try {
			priceList = priceExtractor.parse(i0020Message);
			logger.info("Successfully parsed message");
		} catch (Exception exception) {
			logger.error("Unsuccessfully parsed message", exception);
			throw new RuntimeException("Unsuccessfully parsed message", exception);
		}
		return priceList;
	}

}

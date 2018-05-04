package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.processor.PriceMessageProcessor;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OutOfSequencePriceMessageHandler extends AbstractPriceMessageHandler {

	@Autowired
	private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

	@Autowired
	private PriceMessageProcessor processor;

	public void handleMessage(final ConsumerRecord<?, ?> record) {
		try {
			final String offset = Objects.toString(Long.valueOf(record.offset()));
			final OutOfSequenceOffset outOfSequenceOffset = getOutOfSequenceOffset(record.topic());
			if (shouldProcessMessage(outOfSequenceOffset, offset)) {
				processor.processMessage(record);
				removeOffsetFromOutOfSequenceOffset(outOfSequenceOffset, offset);
			}
		} catch (Exception exception) {
			logger.error("Exception while saving or updating Price", exception);
			throw  exception;
		} finally {
			MDC.clear();
		}
	}

	private boolean shouldProcessMessage(final OutOfSequenceOffset outOfSequenceOffset, final String offset) {
		final List<String> offsetList = new ArrayList<>();
		if (outOfSequenceOffset != null) {
			offsetList.addAll(outOfSequenceOffset.getOffset());
		} else {
			logger.info("No data exists for this topic in db");
		}
		return offsetList.contains(offset);
	}

	private OutOfSequenceOffset getOutOfSequenceOffset(final String topic) {
		return outOfSequenceOffsetRepository.findOne(topic);
	}

	private void removeOffsetFromOutOfSequenceOffset(final OutOfSequenceOffset outOfSequenceOffset, final String offset) {
		final List<String> offsetList = outOfSequenceOffset.getOffset();
		offsetList.remove(offset);
		outOfSequenceOffset.setOffset(offsetList);
		outOfSequenceOffsetRepository.save(outOfSequenceOffset);
	}

}

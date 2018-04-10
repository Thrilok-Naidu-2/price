package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Component
public class OutOfSequenceOffsetFactory {

    @Autowired
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;

    private HashMap<String, OutOfSequenceOffset> outOfSequenceOffsets = new HashMap<>();

    public OutOfSequenceOffset getOutOfSequenceOffset(final String topic) {
        OutOfSequenceOffset outOfSequenceOffset = getOutOfSequenceOffsetFromCache(topic);
        if (outOfSequenceOffset == null) {
            outOfSequenceOffset = getOutOfSequenceOffsetFromDatabase(topic);
        }
        return outOfSequenceOffset;
    }

    private OutOfSequenceOffset getOutOfSequenceOffsetFromCache(final String topic) {
        return outOfSequenceOffsets.get(topic);
    }

    private OutOfSequenceOffset getOutOfSequenceOffsetFromDatabase(final String topic) {
        final OutOfSequenceOffset outOfSequenceOffset = outOfSequenceOffsetRepository.findOne(topic);
        outOfSequenceOffsets.put(topic, outOfSequenceOffset);
        return outOfSequenceOffset;
    }

}

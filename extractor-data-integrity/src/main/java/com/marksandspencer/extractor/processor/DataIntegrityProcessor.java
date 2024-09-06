package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;

import java.time.Instant;

public interface DataIntegrityProcessor {

    DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime);

    DataIntegrityResult getDataIntegrityJsonResult(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime);
}

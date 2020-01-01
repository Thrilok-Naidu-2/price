package com.marksandspencer.extractor.domain.kafka;

import java.time.Instant;

public interface PriceMessage extends  BasePriceMessage {

    String getPriceList();

    String getMessageId();

    Instant getCreatedAt();

    String getIdocNumber();

}
package com.marksandspencer.extractor.domain.kafka;

import java.time.Instant;
import java.util.List;

public interface PriceMessage extends  BasePriceMessage {

    String getPriceList();

    String getMessageId();

    List<? extends PricedArticle> getPricedArticles();

    Instant getCreatedAt();

    String getIdocNumber();

}

package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "header",
        "payload"})
public class I2789Message implements  BasePriceMessage {

    @JsonProperty("header")
    private Header header;

    @JsonProperty("payload")
    private Payload payload;

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(Payload payload) {
        this.payload = payload;
    }

    public String getIdocNumber() {
        return header.getCorrelationId();
    }

    public String getPriceList() {
        return payload.getPrice().getNodeId();
    }

    public String getMessageId() {
        return header.getMessageId();
    }

    public List<? extends PricedArticle> getPricedArticles() {
        return new ArrayList<>();
    }

    public Instant getCreatedAt() {
        Instant instant = InstantUtils.fromIsoDateTime(header.getCreatedTimestamp());
        return instant;
    }


}
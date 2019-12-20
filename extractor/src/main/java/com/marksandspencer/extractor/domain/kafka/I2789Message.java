package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"header",
		"payload"})
public class I2789Message implements  BasePriceMessage{

	@JsonProperty("header")
	private Header header;

	@JsonProperty("payload")
	private Payload payload;

	@JsonProperty("header")
	public Header getHeader() {
		return header;
	}

	@JsonProperty("header")
	public void setHeader(Header header) {
		this.header = header;
	}

	@JsonProperty("payload")
	public Payload getPayload() {
		return payload;
	}

	@JsonProperty("payload")
	public void setPayload(Payload payload) {
		this.payload = payload;
	}

	public String getIdocNumber(){
	return header.getCorrelationId();
	}

	public String getPriceList() {
		return payload.getPrice().getLevel().toString();
	}

	public String getMessageId(){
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
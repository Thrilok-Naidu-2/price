package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.time.LocalDate;

public class PriceListingResponseTest {

    @JsonProperty
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @Field(value = "level")
    private PriceEnums.Level level;

    @JsonProperty
    @Field(value = "nodeId")
    private String nodeId;

    @JsonProperty
    @Field("priceInfo")
    private PriceInfoTest priceInfo;

    @JsonProperty
    @Field("currency")
    private String currency;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public PriceEnums.Level getLevel() {
        return level;
    }

    public void setLevel(PriceEnums.Level level) {
        this.level = level;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public PriceInfoTest getPriceInfo() {
        return priceInfo;
    }

    public void setPriceInfo(PriceInfoTest priceInfo) {
        this.priceInfo = priceInfo;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}

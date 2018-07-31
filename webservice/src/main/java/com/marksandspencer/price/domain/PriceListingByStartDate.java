package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.springframework.data.mongodb.core.mapping.Field;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "level",
        "nodeId",
        "currency",
        "priceInfo"
        })
public class PriceListingByStartDate {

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
    private PriceInfo priceInfo;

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

    public PriceInfo getPriceInfo() {
        return priceInfo;
    }

    public void setPriceInfo(PriceInfo priceInfo) {
        this.priceInfo = priceInfo;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}

package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;


public class Payload {

    @JsonProperty("price")
    @NotNull
    private Price price;

    public Price getPrice() {
        return price;
    }

    public void setPrice(final Price price) {
        this.price = price;
    }

    public static class Price {
        @JsonProperty("productId")
        @JsonPropertyDescription("Unique identifier of the physical product in the units that stock is accounted for and demand calculated. This is taken from the I2789 payload/price/productId")
        @NotNull
        private String productId;

        @JsonProperty("level")
        @JsonPropertyDescription("Location where the price is active - store/website, PriceList or Sales Org. This is based on the field I2789 payload/price/level")
        @NotNull
        private PriceEnums.Level level;

        @JsonProperty("nodeId")
        @JsonPropertyDescription("Location where the price is active - store/website, PriceList or Sales Org.This is based on the field I2789 payload/price/nodeID")
        @Size(max = 13)
        @NotNull
        private String nodeId;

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

    }

}
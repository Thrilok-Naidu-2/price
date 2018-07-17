package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "level",
        "nodeID",
        "sapSiteCode",
        "validFrom",
        "validTo",
        "conditionType",
        "amount",
        "currency"
})

public class PriceListingResponse {

    @JsonProperty
    @Field(value = "productId")
    private String productId;

    @JsonProperty
    @Field(value = "level")
    private PriceEnums.Level level;

    @JsonProperty
    @Field(value = "nodeId")
    private String nodeId;

    @JsonProperty
    @Field(value = "sapSiteCode")
    private String sapSiteCode;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "validFrom")
    private LocalDate validFrom;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "validTo")
    private LocalDate validTo;

    @JsonProperty
    @Field(value = "conditionType")
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    @Field(value = "amount")
    private String amount;

    @JsonProperty
    @Field(value = "currency")
    private String currency;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public PriceEnums.Level getLevel() {
        return level;
    }

    public void setLevel(final PriceEnums.Level level) {
        this.level = level;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(final String nodeId) {
        this.nodeId = nodeId;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(final LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(final LocalDate validTo) {
        this.validTo = validTo;
    }

    public PriceEnums.ConditionType getConditionType() {
        return conditionType;
    }

    public void setConditionType(final PriceEnums.ConditionType conditionType) {
        this.conditionType = conditionType;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceListingResponse priceListingResponse = (PriceListingResponse) o;

        return new EqualsBuilder()
                .append(productId, priceListingResponse.productId)
                .append(level, priceListingResponse.level)
                .append(nodeId, priceListingResponse.nodeId)
                .append(sapSiteCode, priceListingResponse.sapSiteCode)
                .append(validFrom, priceListingResponse.validFrom)
                .append(validTo, priceListingResponse.validTo)
                .append(conditionType, priceListingResponse.conditionType)
                .append(amount, priceListingResponse.amount)
                .append(currency, priceListingResponse.currency)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(level)
                .append(nodeId)
                .append(sapSiteCode)
                .append(validFrom)
                .append(validTo)
                .append(conditionType)
                .append(amount)
                .append(currency)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceListingResponse{"
                + "productId='" + productId + '\''
                + ", level='" + level + '\''
                + ", nodeId='" + nodeId + '\''
                + ", sapSiteCode='" + sapSiteCode + '\''
                + ", validFrom='" + validFrom + '\''
                + ", validTo='" + validTo + '\''
                + ", conditionType='" + conditionType + '\''
                + ", amount='" + amount + '\''
                + ", currency='" + currency + '\''
                + '}';
    }
}

package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

public class PriceInfoTest
{
    @JsonProperty
    @Field(value = "validFrom")
    private String validFrom;

    @JsonProperty
    @Field(value = "validTo")
    private String validTo;

    @Field(value = "lastUpdated")
    @JsonIgnore
    private Instant lastUpdated;

    @JsonProperty
    @Field(value = "conditionType")
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    @Field(value = "unitQty")
    private Integer unitQty;

    @JsonProperty
    @Field(value = "amount")
    private String amount;

    @JsonProperty
    @Field(value = "markdownIndicator")
    private Boolean markdownIndicator;

    @JsonProperty
    @Field(value = "conditionTypeSap")
    private PriceEnums.ConditionTypeSap conditionTypeSap;

    public String getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(String validFrom) {
        this.validFrom = validFrom;

    }

    public String getValidTo() {
        return validTo;
    }

    public void setValidTo(String validTo) {
        this.validTo = validTo;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public PriceEnums.ConditionType getConditionType() {
        return conditionType;
    }

    public void setConditionType(PriceEnums.ConditionType conditionType) {
        this.conditionType = conditionType;
    }

    public Integer getUnitQty() {
        return unitQty;
    }

    public void setUnitQty(Integer unitQty) {
        this.unitQty = unitQty;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public Boolean getMarkdownIndicator() {
        return markdownIndicator;
    }

    public void setMarkdownIndicator(Boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
    }

    public PriceEnums.ConditionTypeSap getConditionTypeSap() {
        return conditionTypeSap;
    }

    public void setConditionTypeSap(PriceEnums.ConditionTypeSap conditionTypeSap) {
        this.conditionTypeSap = conditionTypeSap;
    }


    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceInfoTest priceInfo = (PriceInfoTest) o;

        return new EqualsBuilder()
                .append(validFrom, priceInfo.validFrom)
                .append(validTo, priceInfo.validTo)
                .append(conditionType, priceInfo.conditionType)
                .append(markdownIndicator, priceInfo.markdownIndicator)
                .append(conditionTypeSap, priceInfo.conditionTypeSap)
                .append(amount, priceInfo.amount)
                .append(unitQty, priceInfo.unitQty)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(validFrom)
                .append(validTo)
                .append(conditionType)
                .append(markdownIndicator)
                .append(conditionTypeSap)
                .append(amount)
                .append(unitQty)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceInfo{"
                + "validFrom='" + validFrom + '\''
                + ", validTo='" + validTo + '\''
                + ", conditionType='" + conditionType + '\''
                + ", markdownIndicator='" + markdownIndicator + '\''
                + ", conditionTypeSap='" + conditionTypeSap + '\''
                + ", amount='" + amount + '\''
                + ", unitQty='" + unitQty + '\''
                + '}';
    }
}
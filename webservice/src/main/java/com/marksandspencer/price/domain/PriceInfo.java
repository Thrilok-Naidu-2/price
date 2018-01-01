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
        "validFrom",
        "validTo",
        "amount",
        "conditionType",
        "currency",
        "unitQty",
        "unitOfPrice",
        "conditionTypeSap"
        })
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
//@Document(collection = "PriceInfo")
public class PriceInfo {

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "validFrom")
    private LocalDate validFrom;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "validTo")
    private LocalDate validTo;

    @JsonProperty
    @Field(value = "amount")
    private String amount;

    @JsonProperty
    @Field(value = "conditionType")
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    @Field(value = "currency")
    private String currency;

    @JsonProperty
    @Field(value = "markdownIndicator")
    private boolean markdownIndicator;

    @JsonProperty
    @Field(value = "unitQty")
    private int unitQty;

    @JsonProperty
    @Field(value = "unitOfPrice")
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    @Field(value = "conditionTypeSap")
    private PriceEnums.ConditionTypeSap conditionTypeSap;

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

    public String getAmount() {
        return amount;
    }

    public void setAmount(final String amount) {
        this.amount = amount;
    }

    public PriceEnums.ConditionType getConditionType() {
        return conditionType;
    }

    public void setConditionType(final PriceEnums.ConditionType conditionType) {
        this.conditionType = conditionType;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(final String currency) {
        this.currency = currency;
    }

    public boolean isMarkdownIndicator() {
        return markdownIndicator;
    }

    public void setMarkdownIndicator(final boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
    }

    public int getUnitQty() {
        return unitQty;
    }

    public void setUnitQty(final int unitQty) {
        this.unitQty = unitQty;
    }

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public PriceEnums.ConditionTypeSap getConditionTypeSap() {
        return conditionTypeSap;
    }

    public void setConditionTypeSap(final PriceEnums.ConditionTypeSap conditionTypeSap) {
        this.conditionTypeSap = conditionTypeSap;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceInfo priceInfo = (PriceInfo) o;

        return new EqualsBuilder()
                .append(validFrom, priceInfo.validFrom)
                .append(validTo, priceInfo.validTo)
                .append(amount, priceInfo.amount)
                .append(conditionType, priceInfo.conditionType)
                .append(currency, priceInfo.currency)
                .append(markdownIndicator, priceInfo.markdownIndicator)
                .append(unitOfPrice, priceInfo.unitOfPrice)
                .append(unitQty, priceInfo.unitQty)
                .append(conditionTypeSap, priceInfo.conditionTypeSap)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(validFrom)
                .append(validTo)
                .append(amount)
                .append(conditionType)
                .append(currency)
                .append(markdownIndicator)
                .append(unitOfPrice)
                .append(unitQty)
                .append(conditionTypeSap)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceInfo{"
                + "validFrom='" + validFrom + '\''
                + ", validTo='" + validTo + '\''
                + ", amount='" + amount + '\''
                + ", conditionType='" + conditionType + '\''
                + ", currency='" + currency + '\''
                + ", markdownIndicator='" + markdownIndicator + '\''
                + ", unitOfPrice='" + unitOfPrice + '\''
                + ", unitQty='" + unitQty + '\''
                + ", conditionTypeSap='" + conditionTypeSap + '\''
                + '}';
    }
}

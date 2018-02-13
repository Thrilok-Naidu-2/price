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
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "validFrom",
        "validTo",
        "unitOfPrice",
        "markdownIndicator",
        "conditionType",
        "conditionTypeSap",
        "priceByCurrency"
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
    @Field(value = "conditionType")
    private PriceEnums.ConditionType conditionType;

    @Field(value = "priceByCurrencyList")
    private List<PriceByCurrency> priceByCurrency;

    @JsonProperty
    @Field(value = "markdownIndicator")
    private boolean markdownIndicator;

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

    public PriceEnums.ConditionType getConditionType() {
        return conditionType;
    }

    public void setConditionType(final PriceEnums.ConditionType conditionType) {
        this.conditionType = conditionType;
    }

    public List<PriceByCurrency> getPriceByCurrency() {
        return priceByCurrency;
    }

    public void setPriceByCurrency(final List<PriceByCurrency> priceByCurrency) {
        this.priceByCurrency = priceByCurrency;
    }

    public boolean isMarkdownIndicator() {
        return markdownIndicator;
    }

    public void setMarkdownIndicator(final boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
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
                .append(conditionType, priceInfo.conditionType)
                .append(priceByCurrency, priceInfo.priceByCurrency)
                .append(markdownIndicator, priceInfo.markdownIndicator)
                .append(unitOfPrice, priceInfo.unitOfPrice)
                .append(conditionTypeSap, priceInfo.conditionTypeSap)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(validFrom)
                .append(validTo)
                .append(conditionType)
                .append(priceByCurrency)
                .append(markdownIndicator)
                .append(unitOfPrice)
                .append(conditionTypeSap)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceInfo{"
                + "validFrom='" + validFrom + '\''
                + ", validTo='" + validTo + '\''
                + ", conditionType='" + conditionType + '\''
                + ", priceByCurrency='" + priceByCurrency.toString() + '\''
                + ", markdownIndicator='" + markdownIndicator + '\''
                + ", unitOfPrice='" + unitOfPrice + '\''
                + ", conditionTypeSap='" + conditionTypeSap + '\''
                + '}';
    }
}

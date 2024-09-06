package com.marksandspencer.dataextract.domain.mapper.objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.LocalDate;



public class PriceInfo {

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate validFrom;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate validTo;

    @JsonProperty
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    private Boolean markdownIndicator;

    @JsonProperty
    private PriceEnums.ConditionTypeSap conditionTypeSap;

    @JsonProperty
    private String amount;

    @JsonProperty
    private Integer unitQty;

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

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(final PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public PriceEnums.ConditionType getConditionType() {
        return conditionType;
    }

    public void setConditionType(final PriceEnums.ConditionType conditionType) {
        this.conditionType = conditionType;
    }

    public Boolean isMarkdownIndicator() {
        return markdownIndicator;
    }

    public void setMarkdownIndicator(final Boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
    }

    public PriceEnums.ConditionTypeSap getConditionTypeSap() {
        return conditionTypeSap;
    }

    public void setConditionTypeSap(final PriceEnums.ConditionTypeSap conditionTypeSap) {
        this.conditionTypeSap = conditionTypeSap;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public void setUnitQty(Integer unitQty) {
        this.unitQty = unitQty;
    }

    public Integer getUnitQty() {
        return unitQty;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final PriceInfo priceInfo = (PriceInfo) o;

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

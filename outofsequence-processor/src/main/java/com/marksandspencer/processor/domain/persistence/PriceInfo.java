package com.marksandspencer.processor.domain.persistence;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class PriceInfo {

    @JsonProperty
    private LocalDate validFrom;

    @JsonProperty
    private LocalDate validTo;

    @JsonProperty
    private Instant lastUpdated;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    private List<PriceByCurrency> priceByCurrencyList;

    @JsonProperty
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    private boolean markdownIndicator;

    @JsonProperty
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

    public List<PriceByCurrency> getPriceByCurrencyList() {
        return priceByCurrencyList;
    }

    public void setPriceByCurrencyList(final List<PriceByCurrency> priceByCurrencyList) {
        this.priceByCurrencyList = priceByCurrencyList;
    }

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public PriceEnums.ConditionType getConditionType() {
        return conditionType;
    }

    public void setConditionType(final PriceEnums.ConditionType priceTypeCondition) {
        this.conditionType = priceTypeCondition;
    }

    public boolean isMarkdownIndicator() {
        return markdownIndicator;
    }

    public void setMarkdownIndicator(final boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
    }

    public PriceEnums.ConditionTypeSap getConditionTypeSap() {
        return conditionTypeSap;
    }

    public void setConditionTypeSap(final PriceEnums.ConditionTypeSap conditionTypeSap) {
        this.conditionTypeSap = conditionTypeSap;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }

    @Override
    public String toString() {
        return "PriceInfo{"
            + "validFrom='" + validFrom + '\''
            + ", validTo='" + validTo.toString() + '\''
            + ", lastUpdated='" + lastUpdated.toString() + '\''
            + ", messageId='" + messageId.toString() + '\''
            + ", conditionType='" + conditionType + '\''
            + ", priceByCurrencyList='" + priceByCurrencyList.toString() + '\''
            + ", unitOfPrice='" + unitOfPrice + '\''
            + ", markdownIndicator='" + markdownIndicator + '\''
            + ", conditionTypeSap='" + conditionTypeSap + '\''
            + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceInfo priceInfo = (PriceInfo) o;

        return new EqualsBuilder()
            .append(validFrom, priceInfo.validFrom)
            .append(validTo, priceInfo.validTo)
            .append(lastUpdated, priceInfo.lastUpdated)
            .append(messageId, priceInfo.messageId)
            .append(conditionType, priceInfo.conditionType)
            .append(priceByCurrencyList, priceInfo.priceByCurrencyList)
            .append(unitOfPrice, priceInfo.unitOfPrice)
            .append(markdownIndicator, priceInfo.markdownIndicator)
            .append(conditionTypeSap, priceInfo.conditionTypeSap)
            .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
            .append(validFrom)
            .append(validTo)
            .append(lastUpdated)
            .append(messageId)
            .append(conditionType)
            .append(priceByCurrencyList)
            .append(unitOfPrice)
            .append(markdownIndicator)
            .append(conditionTypeSap)
            .toHashCode();
    }
}

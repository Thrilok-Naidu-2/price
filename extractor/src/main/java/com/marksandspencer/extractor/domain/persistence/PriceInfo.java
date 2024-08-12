package com.marksandspencer.extractor.domain.persistence;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceInfo {

    @JsonProperty
    @Indexed(name = "validFrom_1", background = true)
    private LocalDate validFrom;

    @JsonProperty
    private LocalDate validTo;

    @JsonProperty
    private ReconciliationData reconciliationData;

    @JsonProperty
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    private Boolean markdownIndicator;

    @JsonProperty
    private PriceEnums.ConditionTypeSap conditionTypeSap;

    @JsonProperty
    private Integer unitQty;

    @JsonProperty
    private BigDecimal amount;

    @JsonProperty
    private String promotion;

    @JsonProperty
    private String promotionDescription;

    @JsonProperty
    private String promotionDeactivationIndicator;

    @JsonProperty
    private String tprType;

    @JsonProperty
    private String tprDescription;

    @JsonProperty
    private String averageAmount;

    @JsonProperty
    private BigDecimal foodsLastRetailPrice;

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

    public void setConditionType(final PriceEnums.ConditionType priceTypeCondition) {
        this.conditionType = priceTypeCondition;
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

    public ReconciliationData getReconciliationData() {
        return reconciliationData;
    }

    public void setReconciliationData(final ReconciliationData reconciliationData) {
        this.reconciliationData = reconciliationData;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getUnitQty() {
        return unitQty;
    }

    public void setUnitQty(Integer unitQty) {
        this.unitQty = unitQty;
    }

    public String getPromotion() {
        return promotion;
    }

    public void setPromotion(String promotion) {
        this.promotion = promotion;
    }

    public String getAverageAmount() {
        return averageAmount;
    }

    public void setAverageAmount(final String averageAmount) {
        this.averageAmount = averageAmount;
    }

    public String getPromotionDescription() {
        return promotionDescription;
    }

    public void setPromotionDescription(final String promotionDescription) {
        this.promotionDescription = promotionDescription;
    }

    public String getPromotionDeactivationIndicator() {
        return promotionDeactivationIndicator;
    }

    public void setPromotionDeactivationIndicator(String promotionDeactivationIndicator) {
        this.promotionDeactivationIndicator = promotionDeactivationIndicator;
    }

    public String getTprType() {
        return tprType;
    }

    public void setTprType(final String tprType) {
        this.tprType = tprType;
    }

    public String getTprDescription() {
        return tprDescription;
    }

    public void setTprDescription(final String tprDescription) {
        this.tprDescription = tprDescription;
    }

    public BigDecimal getFoodsLastRetailPrice() {
        return foodsLastRetailPrice;
    }

    public void setFoodsLastRetailPrice(final BigDecimal foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice;
    }

    @Override
    public String toString() {
        return "PriceInfo{"
                + "validFrom='" + validFrom + '\''
                + ", validTo='" + validTo.toString() + '\''
                + ", reconciliationData='" + reconciliationData.toString() + '\''
                + ", conditionType='" + conditionType + '\''
                + ", markdownIndicator='" + markdownIndicator + '\''
                + ", conditionTypeSap='" + conditionTypeSap + '\''
                + ", amount='" + amount.toString() + '\''
                + ", unitQty='" + unitQty + '\''
                + ", promotion='" + promotion + '\''
                + ", promotionDescription='" + promotionDescription + '\''
                + ", promotionDeactivationIndicator='" + promotionDeactivationIndicator + '\''
                + ", tprType='" + tprType + '\''
                + ", tprDescription='" + tprDescription + '\''
                + ", averageAmount='" + averageAmount + '\''
                + ", foodsLastRetailPrice='" + foodsLastRetailPrice + '\''
                + '}';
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
                .append(promotion, priceInfo.promotion)
                .append(promotionDescription, priceInfo.promotionDescription)
                .append(promotionDeactivationIndicator, priceInfo.promotionDeactivationIndicator)
                .append(tprType, priceInfo.tprType)
                .append(tprDescription, priceInfo.tprDescription)
                .append(averageAmount, priceInfo.averageAmount)
                .append(foodsLastRetailPrice, priceInfo.foodsLastRetailPrice)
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
                .append(promotion)
                .append(promotionDescription)
                .append(promotionDeactivationIndicator)
                .append(tprType)
                .append(tprDescription)
                .append(averageAmount)
                .append(foodsLastRetailPrice)
                .toHashCode();
    }
}

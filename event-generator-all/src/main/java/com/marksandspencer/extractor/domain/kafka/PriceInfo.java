package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.PriceEnums;
import com.marksandspencer.extractor.utils.CustomLocalDateEpochDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.LocalDate;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "validFrom",
        "validTo",
        "markdownIndicator",
        "conditionType",
        "conditionTypeSap",
        "amount",
        "foodsLastRetailPrice",
        "unitQty",
        "promotion",
        "averageAmount",
        "lastRetailPrice"
        })

public class PriceInfo {

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    private LocalDate validFrom;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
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
    private String foodsLastRetailPrice;

    @JsonProperty
    private Integer unitQty;

    @JsonProperty
    private String promotion;

    @JsonProperty
    private String averageAmount;

    @JsonProperty
    private String lastRetailPrice;

    @JsonProperty
    private String promotionDescription;

    @JsonProperty
    private String promotionDeactivationIndicator;

    @JsonProperty
    private String tprType;

    @JsonProperty
    private String tprDescription;

    @JsonProperty
    @JsonIgnore
    private ReconciliationData reconciliationData;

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

    public String getFoodsLastRetailPrice() {
        return foodsLastRetailPrice;
    }

    public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice;
    }

    public void setUnitQty(Integer unitQty) {
        this.unitQty = unitQty;
    }

    public Integer getUnitQty() {
        return unitQty;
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

    public void setAverageAmount(String averageAmount) {
        this.averageAmount = averageAmount;
    }

    public String getLastRetailPrice() {
        return lastRetailPrice;
    }

    public void setLastRetailPrice(final String lastRetailPrice) {
        this.lastRetailPrice = lastRetailPrice;
    }

    public String getPromotionDescription() {
        return promotionDescription;
    }

    public void setPromotionDescription(String promotionDescription) {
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

    public void setTprType(String tprType) {
        this.tprType = tprType;
    }

    public String getTprDescription() {
        return tprDescription;
    }

    public void setTprDescription(String tprDescription) {
        this.tprDescription = tprDescription;
    }

    @JsonIgnore
    public ReconciliationData getReconciliationData() {
        return reconciliationData;
    }

    public void setReconciliationData(ReconciliationData reconciliationData) {
        this.reconciliationData = reconciliationData;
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
                .append(foodsLastRetailPrice, priceInfo.foodsLastRetailPrice)
                .append(unitQty, priceInfo.unitQty)
                .append(promotion, priceInfo.promotion)
                .append(averageAmount, priceInfo.averageAmount)
                .append(lastRetailPrice, priceInfo.lastRetailPrice)
                .append(promotionDescription, priceInfo.promotionDescription)
                .append(promotionDeactivationIndicator, priceInfo.promotionDeactivationIndicator)
                .append(tprType, priceInfo.tprType)
                .append(tprDescription, priceInfo.tprDescription)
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
                .append(foodsLastRetailPrice)
                .append(unitQty)
                .append(promotion)
                .append(averageAmount)
                .append(lastRetailPrice)
                .append(promotionDescription)
                .append(promotionDeactivationIndicator)
                .append(tprType)
                .append(tprDescription)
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
                + ", foodsLastRetailPrice='" + foodsLastRetailPrice + '\''
                + ", unitQty='" + unitQty + '\''
                + ", promotion='" + promotion + '\''
                + ", averageAmount='" + averageAmount + '\''
                + ", lastRetailPrice='" + lastRetailPrice + '\''
                + ", promotionDescription='" + promotionDescription + '\''
                + ", promotionDeactivationIndicator='" + promotionDeactivationIndicator + '\''
                + ", tprType='" + tprType + '\''
                + ", tprDescription='" + tprDescription + '\''
                + '}';
    }
}

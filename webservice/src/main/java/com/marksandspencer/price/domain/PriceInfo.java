package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;


import java.time.Instant;
import java.time.LocalDate;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "validFrom",
        "validTo",
        "unitOfPrice",
        "markdownIndicator",
        "conditionType",
        "conditionTypeSap",
        "amount",
        "unitQty",
        "foodsLastRetailPrice"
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

    @JsonProperty
    @Field(value = "promotion")
    private String promotion;

    @JsonProperty
    @Field(value = "averageAmount")
    private String averageAmount;

    @JsonProperty
    private String lastRetailPrice;

    @JsonProperty
    private String promotionDescription;

    @JsonProperty
    private PriceEnums.TprType tprType;

    @JsonProperty
    private PriceEnums.TprDescription tprDescription;

    @JsonProperty
    @Field(value = "foodsLastRetailPrice")
    private String foodsLastRetailPrice;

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

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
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

    public PriceEnums.TprType getTprType() {
        return tprType;
    }

    public void setTprType(PriceEnums.TprType tprType) {
        this.tprType = tprType;
    }

    public PriceEnums.TprDescription getTprDescription() {
        return tprDescription;
    }

    public void setTprDescription(PriceEnums.TprDescription tprDescription) {
        this.tprDescription = tprDescription;
    }

    public String getFoodsLastRetailPrice() {
        return foodsLastRetailPrice; }

    public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice; }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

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
                .append(averageAmount, priceInfo.averageAmount)
                .append(lastRetailPrice, priceInfo.lastRetailPrice)
                .append(promotionDescription, priceInfo.promotionDescription)
                .append(tprType, priceInfo.tprType)
                .append(tprDescription, priceInfo.tprDescription)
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
                .append(averageAmount)
                .append(lastRetailPrice)
                .append(tprDescription)
                .append(tprType)
                .append(promotionDescription)
                .append(foodsLastRetailPrice)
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
                + ", promotion='" + promotion + '\''
                + ", averageAmount='" + averageAmount + '\''
                + ", lastRetailPrice='" + lastRetailPrice + '\''
                + ", promotionDescription='" + promotionDescription + '\''
                + ", tprType='" + tprType + '\''
                + ", tprDescription='" + tprDescription + '\''
                + ", foodsLastRetailPrice='" + foodsLastRetailPrice + '\''
                + '}';
    }
}

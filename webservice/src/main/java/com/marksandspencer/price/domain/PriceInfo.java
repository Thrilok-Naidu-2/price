package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "This is taken from the I0020 AssortmentList/UoM/UoMCondition/ValidFromDate or I0165 Pricing/Article/UOM/Promotion/ValidFromDate")
    private LocalDate validFrom;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "validTo")
    @Schema(description = "This is taken from the I0020 AssortmentList/UoM/UoMCondition/ValidToDate or I0165 Pricing/Article/UOM/Promotion/ValidToDate")
    private LocalDate validTo;

    @Field(value = "lastUpdated")
    @JsonIgnore
    private Instant lastUpdated;

    @JsonProperty
    @Field(value = "conditionType")
    @Schema(description = "Price condition type - Retail, TPR. This is taken from the I0020 AssortmentList/UoM/UoMCondition/CondType or I0165 Pricing/Article/UOM/Promotion/ConditionType and mapped to VKA0 is TPR, ZMSP is MinPrice and VKP0 is Retail")
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    @Field(value = "unitQty")
    @Schema(description = "This is the quantity of price units that the price is associated with i.e. price per 1 KG, price per 10 eaches. "
            + "Used in promotions more than retail prices. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/Quantity or I0165 Pricing/Article/UOM/Promotion/Price/ConditionPricingUnit for the currency")
    private Integer unitQty;

    @JsonProperty
    @Field(value = "amount")
    @Schema(description = "Monetary amount based on PriceUnit. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/Amount or I0165 Pricing/Article/UOM/Promotion/Price/SellingPrice for the currency")
    private String amount;

    @JsonProperty
    @Field(value = "markdownIndicator")
    @Schema(description = "Defines whether this is a markdown price used in clearance sales. This is taken from the I0020 AssortmentList/UoM/UoMCondition/MarkDownInd or or I0165 Pricing/Article/UOM/Promotion/MarkdownInd. True implies the price is a markdown")
    private Boolean markdownIndicator;

    @JsonProperty
    @Field(value = "conditionTypeSap")
    @Schema(description = "Price condition type - to support leagcy. To be removed in next major version. VKP0, VKA0, ZMSP. This is taken from the I0020 AssortmentList/UoM/UoMCondition/CondType or I0165 Pricing/Article/UOM/Promotion/ConditionType")
    private PriceEnums.ConditionTypeSap conditionTypeSap;

    @JsonProperty
    @Field(value = "promotion")
    @Schema(description = "ID of a promotion being used to set the price (only for TPRs) and hence remove any TPR records that are ophaned after a date change. This is taken from the I0020 AssortmentList/UoM/UoMCondition/Promotion or I0165 Pricing/Article/UOM/Promotion/PromoNo")
    private String promotion;


    @JsonProperty
    @Field(value = "averageAmount")
    @Schema(description = "Only populated for a catchweight product (where the productID in the product service cache defines catchweightType = Catchweight) and where unitOfPrice = KGM. "
            + "Calculated by taking the amount and dividing by I0020 AssortmentList/UoM/BUoMConvNumerator or I0165 Pricing/Article/UOM/OrderToBaseUnitNumer and multiply by I0020 AssortmentList/UoM/BUoMConvDenominator or I0165 Pricing/Article/UOM/OrderToBaseUnitDenom, to max 2 decimal places")
    private String averageAmount;

    @JsonProperty
    private String lastRetailPrice;

    @JsonProperty
    @Schema(description = "Text description of the TPR offer e.g. Buy 2 for £1. Mapped by I0020 AssortmentList/UoM/UoMCondition/promotionDescription or I0165 Pricing/Article/UOM/Promotion/PromotionDescription")
    private String promotionDescription;

    @JsonProperty
    @Schema(description = "Alphanumeric code. Defines type of offer for a temporary price reduction (TPR). Mapped by I0020 AssortmentList/UoM/UoMCondition/tprTypeCode or I0165/Pricing/Article/UOM/Promotion/TPRtype . Values for eg : 0001 -ExtraFree , 0002 -GenuineTPR")
    private String tprType;

    @JsonProperty
    @Schema(description = "Name of TPR Type. 0001 = Extra Free, 0002 = Genuine TPR, 0003 = Fixed Price , 0004 = Reduced to Clear. Mapped by  I0020 AssortmentList/UoM/UoMCondition/tprDescription or I0165/Pricing/Article/UOM/Promotion/TPRTypeDescription")
    private String tprDescription;

    @JsonProperty
    @Field(value = "foodsLastRetailPrice")
    @Schema(description = "WAS Price (Previous Price) Only set if the conditionType is TPR. Monetary amount based on Retail PreviousPrice. "
            + "This is taken from the I0020 Payload/AssortmentList/UoM/UoMCondition/UoMConditionValue/FoodsLastRetailPrice for the currency or  I0165 Pricing/Article/UoM/Promotion/FoodsLastRetailPrice")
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

    public String getFoodsLastRetailPrice() {
        return foodsLastRetailPrice;
    }

    public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice;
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

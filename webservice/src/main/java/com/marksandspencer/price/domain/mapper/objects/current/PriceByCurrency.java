package com.marksandspencer.price.domain.mapper.objects.current;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.mapping.Field;


@JsonInclude(JsonInclude.Include.NON_NULL)
@ApiModel(description = "Price By Currency of Current Price")
public class PriceByCurrency {

    @Schema(description = "ISO currency definitions 3 digit. This is taken from the I2789 payload/price/priceByCurrency/currency, where UoM refers to the values used in unitOfPrice")
    private String currency;

    @Schema(description = "Monetary amount based on PriceUnit. This is taken from the This is taken from the I2789 payload/price/priceByCurrency/currency for the currency, and where UoM refers to the values used in unitOfPrice")
    private String amount;

    @Schema(description = "This is the quantity of price units that the price is associated with i.e. price per 1 KG, price per 10 eaches. Used in promotions more than retail prices. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/Quantity or "
            + "I0165 Pricing/Article/UOM/ConditionPricingUnit for the currency, and where UoM refers to the values used in unitOfPrice")
    private String unitQty;

    @JsonProperty
    @Schema(description = "Only populated for a catchweight product. Calculated by taking the amount and dividing by I0020 AssortmentList/UoM/BUoMConvNumerator or I0165 Pricing/Article/UOM/OrderToBaseUnitNumer and multiply by I0020 AssortmentList/UoM/BUoMConvDenominator or "
            + "I0165 Pricing/Article/UOM/OrderToBaseUnitDenom, to max 2 decimal places")
    private String averageAmount;

    @JsonProperty
    @Field("foodsLastRetailPrice")
    @Schema(description = "Only set if the conditionType is TPR. Monetary amount based on Retail PreviousPrice. This is taken from the I0020 payload/price/priceByCurrency/priceInfo/foodsLastRetailPrice for the currency")
    private String foodsLastRetailPrice;

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getUnitQty() {
        return unitQty;
    }

    public void setUnitQty(String unitQty) {
        this.unitQty = unitQty;
    }

    public String getAverageAmount() {
        return averageAmount;
    }

    public void setAverageAmount(String averageAmount) {
        this.averageAmount = averageAmount;
    }

    public String getFoodsLastRetailPrice() {
        return foodsLastRetailPrice;
    }

    public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        PriceByCurrency that = (PriceByCurrency) o;

        return new EqualsBuilder()
                .append(currency, that.currency)
                .append(amount, that.amount)
                .append(unitQty, that.unitQty)
                .append(averageAmount, that.averageAmount)
                .append(foodsLastRetailPrice, that.foodsLastRetailPrice)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(currency)
                .append(amount)
                .append(unitQty)
                .append(averageAmount)
                .append(foodsLastRetailPrice)
                .toHashCode();


    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("currency", currency)
                .append("amount", amount)
                .append("unitQty", unitQty)
                .append("averageAmount", averageAmount)
                .append("foodsLastRetailPrice", foodsLastRetailPrice)
                .toString();
    }
}

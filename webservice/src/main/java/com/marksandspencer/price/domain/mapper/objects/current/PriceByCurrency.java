package com.marksandspencer.price.domain.mapper.objects.current;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.mapping.Field;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class PriceByCurrency {

    private String currency;

    private String amount;

    private String unitQty;

    @JsonProperty
    private String averageAmount;

    @JsonProperty
    @Field("foodsLastRetailPrice")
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
        return foodsLastRetailPrice; }

    public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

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

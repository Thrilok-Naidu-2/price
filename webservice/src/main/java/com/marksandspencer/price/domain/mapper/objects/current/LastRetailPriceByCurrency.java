package com.marksandspencer.price.domain.mapper.objects.current;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class LastRetailPriceByCurrency {

    private String currency;

    private String amount;

    private String unitQty;

    private String lastRetailPrice;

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

    public String getLastRetailPrice() {
        return lastRetailPrice;
    }

    public void setLastRetailPrice(final String lastRetailPrice) {
        this.lastRetailPrice = lastRetailPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        LastRetailPriceByCurrency that = (LastRetailPriceByCurrency) o;

        return new EqualsBuilder()
                .append(currency, that.currency)
                .append(amount, that.amount)
                .append(unitQty, that.unitQty)
                .append(lastRetailPrice, that.lastRetailPrice)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(currency)
                .append(amount)
                .append(unitQty)
                .append(lastRetailPrice)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("currency", currency)
                .append("amount", amount)
                .append("unitQty", unitQty)
                .append("lastRetailPrice", lastRetailPrice)
                .toString();
    }
}

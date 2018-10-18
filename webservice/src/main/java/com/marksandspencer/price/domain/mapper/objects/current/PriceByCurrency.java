package com.marksandspencer.price.domain.mapper.objects.current;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class PriceByCurrency {

    private String currency;

    private String amount;

    private String unitQty;

    private String lastFullPrice;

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

    public String getLastFullPrice() {
        return lastFullPrice;
    }

    public void setLastFullPrice(final String lastFullPrice) {
        this.lastFullPrice = lastFullPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        PriceByCurrency that = (PriceByCurrency) o;

        return new EqualsBuilder()
                .append(currency, that.currency)
                .append(amount, that.amount)
                .append(unitQty, that.unitQty)
                .append(lastFullPrice, that.lastFullPrice)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(currency)
                .append(amount)
                .append(unitQty)
                .append(lastFullPrice)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("currency", currency)
                .append("amount", amount)
                .append("unitQty", unitQty)
                .append("lastFullPrice", lastFullPrice)
                .toString();
    }
}

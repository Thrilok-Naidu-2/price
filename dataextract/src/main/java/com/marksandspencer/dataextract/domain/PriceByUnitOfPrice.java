package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

public class PriceByUnitOfPrice {

    @JsonIgnore
    @JsonProperty
    private boolean active;

    @JsonProperty
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    private List<PriceByCurrency> priceByCurrencyList;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public List<PriceByCurrency> getPriceByCurrencyList() {
        return priceByCurrencyList;
    }

    public void setPriceByCurrencyList(List<PriceByCurrency> priceByCurrencyList) {
        this.priceByCurrencyList = priceByCurrencyList;
    }

    @Override
    public String toString() {
        return "PriceByUnitOfPrice{"
                + "active='" + active + '\''
                + "unitOfPrice='" + unitOfPrice + '\''
                + ", priceByCurrencyList='" + priceByCurrencyList + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceByUnitOfPrice priceByUnitOfPrice = (PriceByUnitOfPrice) o;

        return new EqualsBuilder()
                .append(active, priceByUnitOfPrice.active)
                .append(unitOfPrice, priceByUnitOfPrice.unitOfPrice)
                .append(priceByCurrencyList, priceByUnitOfPrice.priceByCurrencyList)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(active)
                .append(unitOfPrice)
                .append(priceByCurrencyList)
                .toHashCode();
    }

}
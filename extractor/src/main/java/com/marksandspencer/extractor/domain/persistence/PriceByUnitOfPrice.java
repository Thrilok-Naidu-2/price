package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

public class PriceByUnitOfPrice {

    @JsonProperty
    private boolean isActive;

    @JsonProperty
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    private List<PriceInfo> priceInfoList;

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }

    @Override
    public String toString() {
        return "PriceByUnitOfPrice{"
                + "isActive='" + isActive + '\''
                + "unitOfPrice='" + unitOfPrice + '\''
                + ", priceInfoList='" + priceInfoList + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceByUnitOfPrice priceByUnitOfPrice = (PriceByUnitOfPrice) o;

        return new EqualsBuilder()
                .append(isActive, priceByUnitOfPrice.isActive)
                .append(unitOfPrice, priceByUnitOfPrice.unitOfPrice)
                .append(priceInfoList, priceByUnitOfPrice.priceInfoList)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(isActive)
                .append(unitOfPrice)
                .append(priceInfoList)
                .toHashCode();
    }

}

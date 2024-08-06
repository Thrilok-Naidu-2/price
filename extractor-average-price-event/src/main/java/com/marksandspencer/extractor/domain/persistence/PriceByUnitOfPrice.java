package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class PriceByUnitOfPrice implements Cloneable {

    @JsonProperty
    private Boolean active;

    @JsonProperty
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    private List<PriceByCurrency> priceByCurrency;

    private static final Logger logger = LoggerFactory.getLogger(PriceByUnitOfPrice.class);

    public Boolean isActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public List<PriceByCurrency> getPriceByCurrency() {
        return priceByCurrency;
    }

    public void setPriceByCurrency(List<PriceByCurrency> priceByCurrency) {
        this.priceByCurrency = priceByCurrency;
    }

    @Override
    public String toString() {
        return "PriceByUnitOfPrice{"
                + "active='" + active + '\''
                + "unitOfPrice='" + unitOfPrice + '\''
                + ", priceByCurrency='" + priceByCurrency + '\''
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

        final PriceByUnitOfPrice priceByUnitOfPrice = (PriceByUnitOfPrice) o;

        return new EqualsBuilder()
                .append(active, priceByUnitOfPrice.active)
                .append(unitOfPrice, priceByUnitOfPrice.unitOfPrice)
                .append(priceByCurrency, priceByUnitOfPrice.priceByCurrency)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(active)
                .append(unitOfPrice)
                .append(priceByCurrency)
                .toHashCode();
    }

    @Override
    public PriceByUnitOfPrice clone() {
        PriceByUnitOfPrice clone = null;
        try {
            clone = (PriceByUnitOfPrice) super.clone();
            clone.priceByCurrency = new ArrayList<>(priceByCurrency);
        } catch (CloneNotSupportedException exception) {
            logger.error("Error while cloning PriceByUnitOfPrice", exception);
        }
        return clone;
    }
}

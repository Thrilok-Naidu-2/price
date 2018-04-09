package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "unitOfPrice",
        "priceInfoList"
        })
public class PriceByUnitOfPrice {

    @JsonIgnore
    @Field(value = "isActive")
    private boolean active;

    @JsonProperty
    @Field(value = "unitOfPrice")
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    @Field(value = "priceInfoList")
    private List<PriceInfo> priceInfoList;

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

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }

    @Override
    public String toString() {
        return "PriceByUnitOfPrice{"
                + "active='" + active + '\''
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
                .append(active, priceByUnitOfPrice.active)
                .append(unitOfPrice, priceByUnitOfPrice.unitOfPrice)
                .append(priceInfoList, priceByUnitOfPrice.priceInfoList)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(active)
                .append(unitOfPrice)
                .append(priceInfoList)
                .toHashCode();
    }

}
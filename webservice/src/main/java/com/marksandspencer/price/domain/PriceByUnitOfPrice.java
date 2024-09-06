package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "unitOfPrice",
        "priceByCurrency"
        })
public class PriceByUnitOfPrice {

    @JsonIgnore
    @Field(value = "active")
    private Boolean active;

    @JsonProperty
    @Field(value = "unitOfPrice")
    @Schema(description = "If where the productID in the product service cache defines catchweightType = Catchweight' then KGM, else I0020 AssortmentList/BaseUoM or I0165 Pricing/Article/BaseUOM")
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    @Field(value = "priceByCurrency")
    @Schema(description = "ISO currency definitions 3 digit. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/CurrencyKey or I0165 Pricing/Article/UOM/Promotion/Price/CurrencyCode")
    private List<PriceByCurrency> priceByCurrency;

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

}
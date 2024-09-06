package com.marksandspencer.stacktest.domain.event;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.stacktest.domain.enums.PriceEnums;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "assortmentListType",
        "priceHierarchies",
        })
public class Price {

    @JsonProperty
    private String productId;

    @JsonProperty
    private PriceEnums.AssortmentListType assortmentListType;


    @JsonProperty
    private PriceHierarchy priceHierarchy;

    @JsonProperty
    @JsonIgnore
    private String idoc;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public PriceHierarchy getPriceHierarchy() {
        return priceHierarchy;
    }

    public void setPriceHierarchy(PriceHierarchy priceHierarchy) {
        this.priceHierarchy = priceHierarchy;
    }

    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    @JsonIgnore
    public String getIdoc() {
        return idoc;
    }

    public void setIdoc(String idoc) {
        this.idoc = idoc;
    }

    @Override
    public String toString() {
        return "Price{"
                + "productId='" + productId + '\''
                + "assortmentListType='" + assortmentListType + '\''
                + ", priceHierarchy='" + priceHierarchy.toString() + '\''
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

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(productId, price.productId)
                .append(assortmentListType, price.assortmentListType)
                .append(priceHierarchy, price.priceHierarchy)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(priceHierarchy)
                .append(assortmentListType)
                .toHashCode();
    }
}

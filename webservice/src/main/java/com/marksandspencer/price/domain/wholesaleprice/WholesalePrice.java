package com.marksandspencer.price.domain.wholesaleprice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.PriceHierarchy;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "priceHierarchies"
        })
@Document(collection = "#{applicationConfig.getWholesalePriceCollectionName()}")
public class WholesalePrice {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @Field(value = "priceHierarchies")
    private List<PriceHierarchy> priceHierarchies;

    @Field(value = "lastUpdated")
    @JsonIgnore
    private Instant lastUpdated;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public List<PriceHierarchy> getPriceHierarchies() {
        return priceHierarchies;
    }

    public void setPriceHierarchies(final List<PriceHierarchy> priceHierarchies) {
        this.priceHierarchies = priceHierarchies;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final WholesalePrice price = (WholesalePrice) o;

        return new EqualsBuilder()
                .append(productId, price.productId)
                .append(priceHierarchies, price.priceHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(priceHierarchies)
                .toHashCode();
    }

    @Override
    public String toString() {
        String str = "Price{"
                + "productId='" + productId + '\''
                + ", priceHierarchies=" + priceHierarchies
                + '}';
        return str;
    }
}

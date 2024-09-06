package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class Price {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant createdTimeStamp;

    @JsonProperty
    private List<PriceHierarchy> priceHierarchies;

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

    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(final Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }

    @Override
    public String toString() {
        return "Price{"
                + "productId='" + productId + '\''
                + "createdTimeStamp='" + createdTimeStamp + '\''
                + ", priceHierarchies='" + priceHierarchies.toString() + '\''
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
                .append(createdTimeStamp, price.createdTimeStamp)
                .append(priceHierarchies, price.priceHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(priceHierarchies)
                .append(createdTimeStamp)
                .toHashCode();
    }
}

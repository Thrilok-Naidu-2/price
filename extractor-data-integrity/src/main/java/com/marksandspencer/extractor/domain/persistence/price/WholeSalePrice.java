package com.marksandspencer.extractor.domain.persistence.price;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)

@Document(collection = "#{applicationConfig.getWholeSalePriceCollectionName()}")
public class WholeSalePrice {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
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
        return "WholeSalePrice{"
                + "productId='" + productId + '\''
                + "createdTimeStamp='" + createdTimeStamp + '\''
                + ", priceHierarchies='" + priceHierarchies.toString() + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final WholeSalePrice wholeSalePrice = (WholeSalePrice) o;

        return new EqualsBuilder()
                .append(productId, wholeSalePrice.productId)
                .append(createdTimeStamp, wholeSalePrice.createdTimeStamp)
                .append(priceHierarchies, wholeSalePrice.priceHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(priceHierarchies)
                .append(createdTimeStamp	)
                .toHashCode();
    }
}

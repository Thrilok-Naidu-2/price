package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class Price {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    private Instant createdTimeStamp;

    @JsonProperty
    private String lastUpdatedNodeId;

    @JsonProperty
    private List<PriceHierarchy> priceHierarchies;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public List<PriceHierarchy> getPriceHierarchies() {
        return priceHierarchies;
    }

    public void setPriceHierarchies(final List<PriceHierarchy> priceHierarchies) {
        this.priceHierarchies = priceHierarchies;
    }

    public String getLastUpdatedNodeId() {
        return lastUpdatedNodeId;
    }

    public void setLastUpdatedNodeId(String lastUpdatedNodeId) {
        this.lastUpdatedNodeId = lastUpdatedNodeId;
    }

    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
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
                .append(createdTimeStamp, price.createdTimeStamp)
                .append(lastUpdatedNodeId, price.lastUpdatedNodeId)
                .append(priceHierarchies, price.priceHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(assortmentListType)
                .append(createdTimeStamp)
                .append(lastUpdatedNodeId)
                .append(priceHierarchies)
                .toHashCode();
    }

    @Override
    public String toString() {
        String str = "Price{"
                + "productId='" + productId + '\''
                + ", assortmentListType=" + assortmentListType
                + ", createdTimeStamp=" + createdTimeStamp
                + ", lastUpdatedNodeId=" + lastUpdatedNodeId
                + ", priceHierarchies=" + priceHierarchies
                + '}';
        return str;
    }
}

package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)

@Document(collection = "#{@applicationConfig.getCollectionName()}")
@CompoundIndexes({
        @CompoundIndex(def = "{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList':-1, 'priceHierarchies.nodeId':1}", name = "vkp0PriceInfoListnodeid", background = true),
        @CompoundIndex(def = "{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList':-1, 'priceHierarchies.nodeId':1}", name = "vka0PriceInfoListnodeid", background = true)
        })

public class Price {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @SerializedName("_id")
    private String productId;

    @JsonProperty
    private Instant createdTimeStamp;

    @JsonProperty
    private String lastUpdatedNodeId;

    @JsonProperty
    @Indexed(name = "assortmentListType_1", background = true)
    private PriceEnums.AssortmentListType assortmentListType;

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

    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(final Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }

    public String getLastUpdatedNodeId() {
        return lastUpdatedNodeId;
    }

    public void setLastUpdatedNodeId(String lastUpdatedNodeId) {
        this.lastUpdatedNodeId = lastUpdatedNodeId;
    }

    @Override
    public String toString() {
        return "Price{"
                + "productId='" + productId + '\''
                + "createdTimeStamp='" + createdTimeStamp + '\''
                + "lastUpdatedNodeId='" + lastUpdatedNodeId + '\''
                + "assortmentListType='" + assortmentListType + '\''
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
                .append(assortmentListType, price.assortmentListType)
                .append(priceHierarchies, price.priceHierarchies)
                .append(lastUpdatedNodeId, price.lastUpdatedNodeId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(priceHierarchies)
                .append(assortmentListType)
                .append(createdTimeStamp)
                .append(lastUpdatedNodeId)
                .toHashCode();
    }
}

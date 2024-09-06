package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;


@Document(collection = "#{@applicationConfig.getCollectionName()}")
@CompoundIndexes({
        @CompoundIndex(def = "{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList':-1, 'priceHierarchies.nodeId':1}", name = "vkp0PriceInfoList_1.nodeId_1", background = true),
        @CompoundIndex(def = "{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList':-1, 'priceHierarchies.nodeId':1}", name = "vka0PriceInfoList_1.nodeId_1", background = true)
        })

public class Price {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @SerializedName("_id")
    private String productId;

    @JsonProperty
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    private Instant createdTimeStamp;

    @JsonProperty
    private String lastUpdatedNodeId;

    @JsonProperty
    private List<PriceHierarchy> priceHierarchies;

    @JsonProperty
    @Field(value = "adminPrice")
    private AdminPrice adminPrice;

    @JsonProperty
    private String i0016IdocNumber;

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

    public AdminPrice getAdminPrice() {
        return adminPrice;
    }

    public void setAdminPrice(AdminPrice adminPrice) {
        this.adminPrice = adminPrice;
    }

    public String getI0016IdocNumber() {
        return i0016IdocNumber;
    }

    public void setI0016IdocNumber(final String i0016IdocNumber) {
        this.i0016IdocNumber = i0016IdocNumber;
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
                + ", priceHierarchies='" + priceHierarchies.toString() + '\''
                + ", adminPrice='" + adminPrice.toString() + '\''
                + ", i0016IdocNumber='" + i0016IdocNumber + '\''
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
                .append(lastUpdatedNodeId, price.lastUpdatedNodeId)
                .append(priceHierarchies, price.priceHierarchies)
                .append(adminPrice, price.adminPrice)
                .append(i0016IdocNumber, price.i0016IdocNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(priceHierarchies)
                .append(adminPrice)
                .append(createdTimeStamp)
                .append(lastUpdatedNodeId)
                .append(i0016IdocNumber)
                .toHashCode();
    }
}

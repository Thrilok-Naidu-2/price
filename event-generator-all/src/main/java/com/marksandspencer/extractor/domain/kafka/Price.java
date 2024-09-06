package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.PriceEnums;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)


public class Price {

    @JsonProperty("_id")
    private String id;

    @JsonProperty
    private PriceEnums.AssortmentListType assortmentListType;


    @JsonProperty
    private Instant createdTimeStamp;

    @JsonProperty
    private  String lastUpdatedNodeId;

    @JsonProperty
    private List<PriceHierarchy> priceHierarchies;

    public String getId() {
        return id;
    }

    public void setId(final String id) {
        this.id = id;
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


    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(final PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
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
                + "id='" + id + '\''
                + "createdTimeStamp='" + createdTimeStamp + '\''
                + "assortmentListType='" + assortmentListType + '\''
                + "lastUpdatedNodeId='" + lastUpdatedNodeId + '\''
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
                .append(id, price.id)
                .append(createdTimeStamp, price.createdTimeStamp)
                .append(assortmentListType, price.assortmentListType)
                .append(lastUpdatedNodeId, price.lastUpdatedNodeId)
                .append(priceHierarchies, price.priceHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(priceHierarchies)
                .append(assortmentListType)
                .append(createdTimeStamp)
                .append(lastUpdatedNodeId)
                .toHashCode();
    }
}

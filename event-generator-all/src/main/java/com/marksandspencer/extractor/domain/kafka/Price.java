package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import com.marksandspencer.extractor.domain.PriceHierarchy;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)


public class Price {

    @JsonProperty("_id")
    @Id
    private String id;

    @JsonProperty
    private Instant createdTimeStamp;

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

    @Override
    public String toString() {
        return "Price{"
                + "id='" + id + '\''
                + "createdTimeStamp='" + createdTimeStamp + '\''
                + ", priceHierarchies='" + priceHierarchies.toString() + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(id, price.id)
                .append(createdTimeStamp, price.createdTimeStamp)
                .append(priceHierarchies, price.priceHierarchies)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(priceHierarchies)
                .append(createdTimeStamp	)
                .toHashCode();
    }
}

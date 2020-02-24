package com.marksandspencer.extractor.domain.persistence;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)

@Document(collection = "#{@applicationConfig.getPriceMetadataCollectionName()}")
public class PriceMetadata {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @SerializedName("_id")
    private String idocNumber;

    @JsonProperty
    private String topic;

    @JsonProperty
    private Long offset;

    @JsonProperty
    private Instant createdTimeStamp;

    @JsonProperty
    private List<Assortment> assortmentList;

    public List<Assortment> getAssortmentList() {
        return assortmentList;
    }

    public void setAssortmentList(List<Assortment> assortmentList) {
        this.assortmentList = assortmentList;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(String idocNumber) {
        this.idocNumber = idocNumber;
    }


    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Long getOffset() {
        return offset;
    }

    public void setOffset(Long offset) {
        this.offset = offset;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PriceMetadata priceMetadata = (PriceMetadata) o;
        return new EqualsBuilder()
                .append(idocNumber, priceMetadata.idocNumber)
                .append(createdTimeStamp, priceMetadata.createdTimeStamp)
                .append(topic, priceMetadata.topic)
                .append(offset, priceMetadata.offset)
                .append(assortmentList, priceMetadata.assortmentList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(idocNumber)
                .append(topic)
                .append(offset)
                .append(createdTimeStamp)
                .append(assortmentList)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceMetadata{"
                + "idocNumber='" + idocNumber + '\''
                + " topic='" + topic + '\''
                + " offset='" + offset + '\''
                + " createdTimeStamp=" + createdTimeStamp +  '\''
                + " assortment=" + assortmentList + '\''
                + '}';
    }
}

package com.marksandspencer.extractor.domain.persistence;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)

@Document(collection = "#{@applicationConfig.getPriceDataIntegrityCollectionName()}")
public class PriceReconciliationData {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @SerializedName("_id")
    private String idocNumber;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String topic;

    @JsonProperty
    private Long offset;

    @JsonProperty
    private Instant createdTimeStamp;

    @JsonProperty
    @Indexed(name = "lastUpdatedEs_1", background = true)
    private Instant lastUpdatedEs;

    @JsonProperty
    private List<Assortment> assortmentList;

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }

    public List<Assortment> getAssortmentList() {
        return assortmentList;
    }

    public void setAssortmentList(List<Assortment> assortmentList) {
        this.assortmentList = assortmentList;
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

    public Instant getLastUpdatedEs() {
        return lastUpdatedEs;
    }

    public void setLastUpdatedEs(Instant lastUpdatedEs) {
        this.lastUpdatedEs = lastUpdatedEs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PriceReconciliationData priceReconciliationData = (PriceReconciliationData) o;
        return new EqualsBuilder()
                .append(idocNumber, priceReconciliationData.idocNumber)
                .append(messageId, priceReconciliationData.messageId)
                .append(createdTimeStamp, priceReconciliationData.createdTimeStamp)
                .append(lastUpdatedEs, priceReconciliationData.lastUpdatedEs)
                .append(topic, priceReconciliationData.topic)
                .append(offset, priceReconciliationData.offset)
                .append(assortmentList, priceReconciliationData.assortmentList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(idocNumber)
                .append(messageId)
                .append(topic)
                .append(offset)
                .append(createdTimeStamp)
                .append(lastUpdatedEs)
                .append(assortmentList)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceReconciliationData{"
                + "idocNumber='" + idocNumber + '\''
                + " messageId='" + messageId + '\''
                + " topic='" + topic + '\''
                + " offset='" + offset + '\''
                + " createdTimeStamp=" + createdTimeStamp +  '\''
                + " lastUpdatedEs=" + lastUpdatedEs +  '\''
                + " assortmentList=" + assortmentList.toString() + '\''
                + '}';
    }
}

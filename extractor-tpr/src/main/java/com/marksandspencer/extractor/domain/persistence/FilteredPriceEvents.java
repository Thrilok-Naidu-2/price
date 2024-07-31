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

@Document(collection = "#{@applicationConfig.getFilteredPriceEventsCollectionName()}")
public class FilteredPriceEvents {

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
    @Indexed(name = "lastUpdatedSource_1", background = true)
    private Instant lastUpdatedSource;

    @JsonProperty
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

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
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
        FilteredPriceEvents filteredPriceEvents = (FilteredPriceEvents) o;
        return new EqualsBuilder()
                .append(idocNumber, filteredPriceEvents.idocNumber)
                .append(messageId, filteredPriceEvents.messageId)
                .append(lastUpdatedSource, filteredPriceEvents.lastUpdatedSource)
                .append(lastUpdatedEs, filteredPriceEvents.lastUpdatedEs)
                .append(topic, filteredPriceEvents.topic)
                .append(offset, filteredPriceEvents.offset)
                .append(assortmentList, filteredPriceEvents.assortmentList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(idocNumber)
                .append(messageId)
                .append(topic)
                .append(offset)
                .append(lastUpdatedSource)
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
                + " lastUpdatedSource=" + lastUpdatedSource +  '\''
                + " lastUpdatedEs=" + lastUpdatedEs +  '\''
                + " assortmentList=" + assortmentList.toString() + '\''
                + '}';
    }
}

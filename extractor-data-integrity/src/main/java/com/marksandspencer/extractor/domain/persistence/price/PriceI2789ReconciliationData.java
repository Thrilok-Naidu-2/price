package com.marksandspencer.extractor.domain.persistence.price;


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

@Document(collection = "#{@applicationConfig.getPriceDataIntegrityCollectionName()}")
public class PriceI2789ReconciliationData {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @SerializedName("_id")
    private String idocNumber;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private Instant createdTimeStamp;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PriceI2789ReconciliationData priceReconciliationData = (PriceI2789ReconciliationData) o;
        return new EqualsBuilder()
                .append(idocNumber, priceReconciliationData.idocNumber)
                .append(messageId, priceReconciliationData.messageId)
                .append(createdTimeStamp, priceReconciliationData.createdTimeStamp)
                .append(assortmentList, priceReconciliationData.assortmentList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(idocNumber)
                .append(messageId)
                .append(createdTimeStamp)
                .append(assortmentList)
                .toHashCode();
    }


    @Override
    public String toString() {
        return "PriceReconciliationData{"
                + "idocNumber='" + idocNumber + '\''
                + " messageId='" + messageId + '\''
                + " createdTimeStamp=" + createdTimeStamp +  '\''
                + " assortmentList=" + assortmentList.toString() + '\''
                + '}';
    }
}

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

@Document(collection = "#{@applicationConfig.getFilteredPriceEventsCollectionName()}")
public class FilteredPriceEvent {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @SerializedName("_id")
    private String idocNumber;

    @JsonProperty
    private Instant lastUpdatedSource;

    @JsonProperty
    private List<Assortment> assortmentList;

    @JsonProperty
    private Instant lastUpdatedEs;

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(String idocNumber) {
        this.idocNumber = idocNumber;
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
        FilteredPriceEvent priceReconciliationData = (FilteredPriceEvent) o;
        return new EqualsBuilder()
                .append(idocNumber, priceReconciliationData.idocNumber)
                .append(lastUpdatedSource, priceReconciliationData.lastUpdatedSource)
                .append(assortmentList, priceReconciliationData.assortmentList)
                .append(lastUpdatedEs, priceReconciliationData.lastUpdatedEs)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(idocNumber)
                .append(lastUpdatedSource)
                .append(assortmentList)
                .append(lastUpdatedEs)
                .toHashCode();
    }


    @Override
    public String toString() {
        return "PriceReconciliationData{"
                + "idocNumber='" + idocNumber + '\''
                + " lastUpdatedSource=" + lastUpdatedSource +  '\''
                + " assortmentList=" + assortmentList.toString() + '\''
                + " lastUpdatedEs=" + lastUpdatedEs.toString() + '\''
                + '}';
    }
}

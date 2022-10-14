package com.marksandspencer.extractor.domain.projection;


import com.marksandspencer.extractor.domain.persistence.price.PriceEnums;

import java.time.LocalDate;
import java.util.List;

public class PriceQueryResultSet {

    private  String idocNumber;

    private LocalDate lastUpdated;

    private List<PriceEnums.AssortmentListType> assortmentListType;

    private List<String> nodeId;

    private  List<String> changeId;

    private List<String> productId;

    private List<String> filteredReason;

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public List<String> getNodeId() {
        return nodeId;
    }

    public void setNodeId(List<String> nodeId) {
        this.nodeId = nodeId;
    }

    public List<String> getChangeId() {
        return changeId;
    }

    public void setChangeId(List<String> changeId) {
        this.changeId = changeId;
    }

    public List<String> getProductId() {
        return productId;
    }

    public void setProductId(List<String> productId) {
        this.productId = productId;
    }

    public List<String> getFilteredReason() {
        return filteredReason;
    }

    public void setFilteredReason(List<String> filteredReason) {
        this.filteredReason = filteredReason;
    }

    public List<PriceEnums.AssortmentListType> getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(List<PriceEnums.AssortmentListType> assortmentListType) {
        this.assortmentListType = assortmentListType;
    }
}

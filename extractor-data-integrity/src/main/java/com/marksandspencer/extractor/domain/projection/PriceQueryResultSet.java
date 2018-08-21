package com.marksandspencer.extractor.domain.projection;


import java.time.LocalDate;

public class PriceQueryResultSet {

    private  String idocNumber;

    private LocalDate lastUpdated;

    private  String nodeId;

    private  String conditionTypeSap;

    private  String unitOfPrice;

    private String productId;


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

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getConditionTypeSap() {
        return conditionTypeSap;
    }

    public void setConditionTypeSap(String conditionTypeSap) {
        this.conditionTypeSap = conditionTypeSap;
    }

    public String getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(String unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }


}

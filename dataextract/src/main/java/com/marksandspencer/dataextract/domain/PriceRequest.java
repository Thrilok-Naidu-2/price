package com.marksandspencer.dataextract.domain;


public class PriceRequest {

    private String nodeId;

    private PriceEnums.Group group;

    private String url;

    private String dbQuery;

    private String queryType;

    private PriceEnums.PriceType priceType;

    private String allowDiskUse;

    private boolean isStorePrice;

    private boolean priceListByStartDate;

    private String extractName = "";

    public boolean isPriceListByStartDate() {
        return priceListByStartDate;
    }

    public void setPriceListByStartDate(boolean priceListByStartDate) {
        this.priceListByStartDate = priceListByStartDate;
    }

    public String getExtractName() {
        return extractName;
    }

    public void setExtractName(String extractName) {
        this.extractName = extractName;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(final String nodeId) {
        this.nodeId = nodeId;
    }

    public PriceEnums.Group getGroup() {
        return group;
    }

    public void setGroup(PriceEnums.Group group) {
        this.group = group;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public String getDbQuery() {
        return dbQuery;
    }

    public void setDbQuery(final String dbQuery) {
        this.dbQuery = dbQuery;
    }

    public String getQueryType() {
        return queryType;
    }

    public void setQueryType(final String queryType) {
        this.queryType = queryType;
    }

    public PriceEnums.PriceType getPriceType() {
        return priceType;
    }

    public void setPriceType(PriceEnums.PriceType priceType) {
        this.priceType = priceType;
    }

    public String getAllowDiskUse() {
        return allowDiskUse;
    }

    public void setAllowDiskUse(String allowDiskUse) {
        this.allowDiskUse = allowDiskUse;
    }

    public boolean isStorePrice() {
        return isStorePrice;
    }

    public void setStorePrice(boolean storePrice) {
        isStorePrice = storePrice;
    }
}

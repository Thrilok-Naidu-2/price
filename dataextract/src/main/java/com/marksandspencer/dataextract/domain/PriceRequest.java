package com.marksandspencer.dataextract.domain;


public class PriceRequest {

    private String priceListId;

    private PriceEnums.Group group;

    private String url;

    private String dbQuery;

    private String queryType;

    private String allowDiskUse;

    private boolean isStorePrice;

    public String getPriceListId() {
        return priceListId;
    }

    public void setPriceListId(final String priceListId) {
        this.priceListId = priceListId;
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

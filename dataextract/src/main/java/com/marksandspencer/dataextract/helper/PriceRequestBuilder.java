package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import org.apache.commons.lang3.StringUtils;


public class PriceRequestBuilder {

    private String nodeId;

    private PriceEnums.Group group;

    private String url;

    private String queryType;

    private PriceEnums.PriceType priceType;

    private boolean isStorePrice = false;

    private ParallelPriceQueryHelper parallelPriceQueryHelper;

    private PriceProcessorHelper priceProcessorHelper;

    private String updatedSince = null;

    private String startDate = null;

    private String endDate = null;

    public PriceRequestBuilder(ParallelPriceQueryHelper parallelPriceQueryHelper, PriceProcessorHelper priceProcessorHelper) {
        this.parallelPriceQueryHelper = parallelPriceQueryHelper;
        this.priceProcessorHelper = priceProcessorHelper;
    }
    
    public PriceRequestBuilder nodeId(final String nodeId) {
        this.nodeId = nodeId;
        return this;
    }

    public PriceRequestBuilder group(final PriceEnums.Group group) {
        this.group = group;
        return this;
    }

    public PriceRequestBuilder url(final String url) {
        this.url = url;
        return this;
    }

    public PriceRequestBuilder queryType(final String queryType) {
        this.queryType = queryType;
        return this;
    }

    public PriceRequestBuilder priceType(final PriceEnums.PriceType priceType) {
        this.priceType = priceType;
        return this;
    }

    public PriceRequestBuilder isStorePrice(final boolean isStorePrice) {
        this.isStorePrice = isStorePrice;
        return this;
    }

    public PriceRequestBuilder updatedSince(final String updatedSince) {
        this.updatedSince = updatedSince;
        return this;
    }

    public PriceRequestBuilder startDate(final String startDate) {
        this.startDate = startDate;
        return this;
    }

    public PriceRequestBuilder endDate(final String endDate) {
        this.endDate = endDate;
        return this;
    }

    public PriceRequest priceListByStartDateBuild() {
        String query = buildPriceListByStartDateQuery(nodeId, startDate, endDate);
        String allowDiskUse = setAllowDiskUse(queryType);
        return buildPriceRequest(query, allowDiskUse);
    }

    public PriceRequest build() {
        String query = buildQuery(nodeId, queryType, priceType, isStorePrice, updatedSince);
        String allowDiskUse = setAllowDiskUse(queryType);
        return buildPriceRequest(query, allowDiskUse);
    }

    private PriceRequest buildPriceRequest(String query, String allowDiskUse) {
        PriceRequest priceRequest = new PriceRequest();
        priceRequest.setNodeId(nodeId);
        priceRequest.setGroup(group);
        priceRequest.setUrl(url);
        priceRequest.setQueryType(queryType);
        priceRequest.setPriceType(priceType);
        priceRequest.setDbQuery(query);
        priceRequest.setStorePrice(isStorePrice);
        priceRequest.setAllowDiskUse(allowDiskUse);
        return  priceRequest;
    }

    private String buildPriceListByStartDateQuery(String nodeId, String startDate, String endDate) {
        String dbQuery = parallelPriceQueryHelper.getQueryForPriceListByStartDate(nodeId, startDate, endDate);
        return dbQuery;
    }

    private String buildQuery(String nodeId, String queryType, PriceEnums.PriceType priceType, boolean isStorePrice, String updatedSince) {
        String dbQuery = null;
        boolean isDeltaPrice = null != updatedSince;
        if (isDeltaPrice) {
            if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.NODEID) && isStorePrice) {
                String nodeIds = priceProcessorHelper.getStoresForPriceListAndPriceList(nodeId);
                dbQuery = parallelPriceQueryHelper.getQueryForDeltaPriceListIdAndStoreIds(nodeIds, updatedSince, priceType);
            } else if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.NODEID) && !isStorePrice) {
                dbQuery = parallelPriceQueryHelper.getDeltaQueryForPriceListId(nodeId, updatedSince, priceType);
            }
        } else {
            if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.NODEID) && isStorePrice) {
                String nodeIds = priceProcessorHelper.getStoresForPriceListAndPriceList(nodeId);
                dbQuery = parallelPriceQueryHelper.getQueryForPriceListIdAndStoreIds(nodeIds, priceType);
            } else if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.NODEID) && !isStorePrice) {
                dbQuery = parallelPriceQueryHelper.getQueryForPriceListId(nodeId, priceType);
            } else if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.COSTPRICE)) {
                dbQuery = parallelPriceQueryHelper.getQueryForCostPrice();
            }
        }
        return dbQuery;
    }

    private String setAllowDiskUse(String queryType) {
        String allowDiskUse = null;
        if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.NODEID)) {
            allowDiskUse = "true";
        } else if (StringUtils.equalsIgnoreCase(queryType, PriceConstants.COSTPRICE)) {
            allowDiskUse = "false";
        }
        return allowDiskUse;
    }
}

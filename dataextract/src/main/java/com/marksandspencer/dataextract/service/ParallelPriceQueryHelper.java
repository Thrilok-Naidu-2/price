package com.marksandspencer.dataextract.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class ParallelPriceQueryHelper extends BasePriceQueryHelper {

    public String getQueryForPriceListIdAndStoreIds(final String nodeIds) {
        String filterCondition = filterConditionForPriceListIdAndStoreIds(nodeIds);
        String dbQuery = matchStageForPriceListIdAndStoreIds(nodeIds)
                + matchStageForPriceByUnitOfPriceList()
                + filterPriceHierarchyUsingNodeId(filterCondition)
                + project()
                + exclusionProject();

        return dbQuery;
    }

    public String getQueryForDeltaPriceListIdAndStoreIds(final String nodeIds, final String updatedSince) {
        String filterCondition = filterConditionForPriceListIdAndStoreIds(nodeIds);
        String dbQuery = matchStageForPriceListIdAndStoreIds(nodeIds)
                + deltaSinceUpdatedDate(updatedSince)
                + matchStageForPriceByUnitOfPriceList()
                + filterPriceHierarchyUsingNodeIdAndLastUpdatedDate(filterCondition, updatedSince)
                + project()
                + exclusionProject();
        return dbQuery;
    }

    public String getQueryForPriceListId(final String nodeId) {
        String filterCondition = filterConditionForPriceListId(nodeId);
        String dbQuery = matchStageForNodeId(nodeId)
                + matchStageForPriceByUnitOfPriceList()
                + filterPriceHierarchyUsingNodeId(filterCondition)
                + project()
                + exclusionProject();
        return dbQuery;
    }

    public String getDeltaQueryForPriceListId(final String nodeId, final String updatedSince) {
        String filterCondition = filterConditionForPriceListId(nodeId);
        String dbQuery = matchStageForNodeId(nodeId)
                + deltaSinceUpdatedDate(updatedSince)
                + matchStageForPriceByUnitOfPriceList()
                + filterPriceHierarchyUsingNodeIdAndLastUpdatedDate(filterCondition, updatedSince)
                + project()
                + exclusionProject();
        return dbQuery;
    }

    public String getQueryForPriceListByStartDate(final String nodeId, final String startDate, final String endDate) {
        String dbQuery = mapPriceListByStartdate(nodeId, startDate, endDate);
        return dbQuery;
    }

    public String getQueryForCostPrice() {
        String dbQuery = "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
        return dbQuery;
    }

    private String matchStageForNodeId(String nodeId) {
        return "{'$match':{'priceHierarchies.nodeId':'" + nodeId + "'}}#";
    }

    private String deltaSinceUpdatedDate(String lastUpdatedEs) {
        //return "{'$match':{'priceHierarchies.nodeId':'" + nodeId + "'}, {'priceHierarchies.lastUpdated': { '$gte': " + lastUpdated + " }}}#";
        Instant sinceThenInUtc = Instant.parse(lastUpdatedEs).minus(1, ChronoUnit.HOURS);

        return "{'$match':{ 'priceHierarchies.lastUpdatedEs': { $gte: new ISODate('" + sinceThenInUtc.toString() + "')}}}#";
    }


    private String matchStageForPriceListIdAndStoreIds(String nodeIds) {
        return "{'$match':{'priceHierarchies.nodeId': { '$in':[" + nodeIds + "]}}}#";
    }

    private String filterConditionForPriceListId(String nodeId) {
        return "{'$in': ['$$$this.nodeId', ['" + nodeId + "']]}";
    }

    private String filterConditionForPriceListIdAndStoreIds(String nodeIds) {
        return "{'$in': ['$$$this.nodeId', [" + nodeIds + "]]}";
    }
}

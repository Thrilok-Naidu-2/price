package com.marksandspencer.dataextract.service;

public class ParallelPriceQueryHelper extends BasePriceQueryHelper {

    public String getQueryForPriceListIdAndStoreIds(final String nodeIds) {
        String dbQuery = matchStageForPriceListIdAndStoreIds(nodeIds)
                + unwindStage("priceHierarchies")
                + matchStageForPriceListIdAndStoreIds(nodeIds)
                + unwindStage("priceHierarchies.priceByUnitOfPriceList")
                + matchStageForPriceByUnitOfPriceList()
                + addFieldsStageForPriceCurrency()
                + addFieldStageForPriceInfoList()
                + groupStage()
                + addFieldsStageForPriceCurrencyAndProductId()
                + projectStage();

        return dbQuery;
    }

    public String getQueryForDeltaPriceListIdAndStoreIds(final String nodeIds, final String updatedSince) {
        String dbQuery = matchStageForPriceListIdAndStoreIds(nodeIds)
                + unwindStage("priceHierarchies")
                + matchStageForPriceListIdAndStoreIds(nodeIds)
                + deltaSinceUpdatedDate(updatedSince)
                + unwindStage("priceHierarchies.priceByUnitOfPriceList")
                + matchStageForPriceByUnitOfPriceList()
                + addFieldsStageForPriceCurrency()
                + addFieldStageForPriceInfoList()
                + groupStage()
                + addFieldsStageForPriceCurrencyAndProductId()
                + projectStage();

        return dbQuery;
    }

    public String getQueryForPriceListId(final String nodeId) {
        String dbQuery = matchStageForNodeId(nodeId)
                + unwindStage("priceHierarchies")
                + matchStageForNodeId(nodeId)
                + unwindStage("priceHierarchies.priceByUnitOfPriceList")
                + matchStageForPriceByUnitOfPriceList()
                + addFieldsStageForPriceCurrency()
                + addFieldStageForPriceInfoList()
                + groupStage()
                + addFieldsStageForPriceCurrencyAndProductId()
                + projectStage();

        return dbQuery;
    }

    public String getDeltaQueryForPriceListId(final String nodeId, final String updatedSince) {
        String dbQuery = matchStageForNodeId(nodeId)
                + unwindStage("priceHierarchies")
                + matchStageForNodeId(nodeId)
                + deltaSinceUpdatedDate(updatedSince)
                + unwindStage("priceHierarchies.priceByUnitOfPriceList")
                + matchStageForPriceByUnitOfPriceList()
                + addFieldsStageForPriceCurrency()
                + addFieldStageForPriceInfoList()
                + groupStage()
                + addFieldsStageForPriceCurrencyAndProductId()
                + projectStage();

        return dbQuery;
    }

    public String getQueryForCostPrice() {
        String dbQuery = "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
        return dbQuery;
    }

    private String matchStageForNodeId(String nodeId) {
        return "{'$match':{'priceHierarchies.nodeId':'" + nodeId + "'}}#";
    }

    private String deltaSinceUpdatedDate(String lastUpdated) {
        //return "{'$match':{'priceHierarchies.nodeId':'" + nodeId + "'}, {'priceHierarchies.lastUpdated': { '$gte': " + lastUpdated + " }}}#";
        return "{'$match':{ 'priceHierarchies.lastUpdated': { $gte: new ISODate('" + lastUpdated + "')}}}#";
    }


    private String matchStageForPriceListIdAndStoreIds(String nodeIds) {
        return "{'$match':{'priceHierarchies.nodeId': { '$in':[" + nodeIds + "]}}}#";

    }
}

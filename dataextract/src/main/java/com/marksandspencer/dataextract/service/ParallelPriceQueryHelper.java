package com.marksandspencer.dataextract.service;


import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;
import org.apache.commons.lang3.StringUtils;

public class ParallelPriceQueryHelper extends BasePriceQueryHelper {

    private PriceProcessorHelper priceProcessorHelper;

    public ParallelPriceQueryHelper(final PriceProcessorHelper priceProcessorHelper) {
        this.priceProcessorHelper  = priceProcessorHelper;
    }

    public String getQueryForNodeIdAndStoreIds(final String nodeIds) {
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

    public String getQueryForNodeId(final String nodeId) {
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

    public String getQueryForCostPrice() {
        String dbQuery = "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
        return dbQuery;
    }

    private String matchStageForNodeId(String nodeId) {
        return "{'$match':{'priceHierarchies.nodeId':'" + nodeId + "'}}#";
    }

    private String matchStageForPriceListIdAndStoreIds(String nodeIds) {
        return "'$match':{'priceHierarchies.nodeId': { '$in':[" + nodeIds + "]}}}#";

    }


        /** Sets the dbquery (to be passed to the aci container)based on query type in the Pricerequest.
         * @param priceRequest Input pricerequest
         */
    public void getDbQueryAndUpdate(final PriceRequest priceRequest ) {
        String dbQuery = null;
        if (StringUtils.equals(priceRequest.getQueryType() , PriceConstants.NODEID) && !priceRequest.isStorePrice()) {
            dbQuery = "{"
                    + "'$match':{'priceHierarchies.nodeId':'" + priceRequest.getNodeId() + "'}}#"
                    + "{'$unwind':'$priceHierarchies'}#"
                    + "{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getNodeId() + "'}}#"
                    + "{'$unwind':'$priceHierarchies.priceByUnitOfPriceList'}#"
                    + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"

                    + "{'$addFields': {"
                    + "'priceByCurrency': {"
                    + "'$arrayElemAt': ["
                    + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
                    + "]"
                    + "}}"
                    + "}#"

                    + "{'$addFields': {"
                    + "'priceByCurrency.priceInfoList': {"
                    + "'$map': {"
                    + "'input':'$priceByCurrency.mergedPriceInfoList',"
                    + "'as':'priceInfoList',"
                    + "'in': {"
                    + "'amount': '$$$priceInfoList.amount',"
                    + "'unitOfPrice': '$priceHierarchies.priceByUnitOfPriceList.unitOfPrice',"
                    + "'conditionType': '$$$priceInfoList.conditionType',"
                    + "'conditionTypeSap': '$$$priceInfoList.conditionTypeSap',"

                    + "'validFrom': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$$$$priceInfoList.validFrom'"
                    + "}},"

                    + "'validTo': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$$$priceInfoList.validTo'"
                    + "}},"

                    + "'markdownIndicator': '$$$priceInfoList.markdownIndicator',"
                    + "'unitQty': '$$$priceInfoList.unitQty'"

                    + "}}}}}#"

                    + "{'$group': {"
                    + "'_id':'$_id',"
                    + "'priceHierarchies':{'$push':'$priceHierarchies'},"
                    + "'priceByCurrency':{'$push':'$priceByCurrency'}"
                    + "}}#"

                    + "{'$addFields':{'priceHierarchies.priceByCurrency': '$priceByCurrency','productId':'$_id'}}#"

                    + "{'$project': {"
                    + "'_id': 0,"
                    + "'_class': 0,"
                    + "'createdTimeStamp': 0,"
                    + "'lastUpdated':0,"
                    + "'priceHierarchies.lastUpdated': 0,"
                    + "'priceHierarchies.priceByUnitOfPriceList': 0,"
                    + "'priceHierarchies.priceByCurrency.vkp0PriceInfoList': 0,"
                    + "'priceHierarchies.priceByCurrency.vka0PriceInfoList': 0,"
                    + "'priceHierarchies.priceByCurrency.mergedPriceInfoList': 0,"
                    + "'priceHierarchies.priceByCurrency.priceInfoList.lastUpdated': 0,"
                    + "'priceHierarchies.priceByCurrency.priceInfoList.messageId': 0,"
                    + "'priceByCurrency':0"
                    + "}}";
        } else  if (StringUtils.equals(priceRequest.getQueryType() , PriceConstants.NODEID) && priceRequest.isStorePrice()) {
            String storeId = priceProcessorHelper.getStoresForPriceListAndPriceList(priceRequest.getNodeId());
            dbQuery = "{"
                    + "'$match':{'priceHierarchies.nodeId': { '$in':[" + storeId + "]}}}#"
                    + "{'$unwind':'$priceHierarchies'}#"
                    + "{'$match':{'priceHierarchies.nodeId': { '$in':[" + storeId + "]}}}#"
                    + "{'$unwind':'$priceHierarchies.priceByUnitOfPriceList'}#"
                    + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"

                    + "{'$addFields': {"
                    + "'priceByCurrency': {"
                    + "'$arrayElemAt': ["
                    + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
                    + "]"
                    + "}}"
                    + "}#"

                    + "{'$addFields': {"
                    + "'priceByCurrency.priceInfoList': {"
                    + "'$map': {"
                    + "'input':'$priceByCurrency.mergedPriceInfoList',"
                    + "'as':'priceInfoList',"
                    + "'in': {"
                    + "'amount': '$$$priceInfoList.amount',"
                    + "'unitOfPrice': '$priceHierarchies.priceByUnitOfPriceList.unitOfPrice',"
                    + "'conditionType': '$$$priceInfoList.conditionType',"
                    + "'conditionTypeSap': '$$$priceInfoList.conditionTypeSap',"

                    + "'validFrom': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$$$$priceInfoList.validFrom'"
                    + "}},"

                    + "'validTo': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$$$priceInfoList.validTo'"
                    + "}},"

                    + "'markdownIndicator': '$$$priceInfoList.markdownIndicator',"
                    + "'unitQty': '$$$priceInfoList.unitQty'"

                    + "}}}}}#"

                    + "{'$group': {"
                    + "'_id':'$_id',"
                    + "'priceHierarchies':{'$push':'$priceHierarchies'},"
                    + "'priceByCurrency':{'$push':'$priceByCurrency'}"
                    + "}}#"

                    + "{'$addFields':{'priceHierarchies.priceByCurrency': '$priceByCurrency','productId':'$_id'}}#"

                    + "{'$project': {"
                    + "'_id': 0,"
                    + "'_class': 0,"
                    + "'createdTimeStamp': 0,"
                    + "'lastUpdated':0,"
                    + "'priceHierarchies.lastUpdated': 0,"
                    + "'priceHierarchies.priceByUnitOfPriceList': 0,"
                    + "'priceHierarchies.priceByCurrency.vkp0PriceInfoList': 0,"
                    + "'priceHierarchies.priceByCurrency.vka0PriceInfoList': 0,"
                    + "'priceHierarchies.priceByCurrency.mergedPriceInfoList': 0,"
                    + "'priceHierarchies.priceByCurrency.priceInfoList.lastUpdated': 0,"
                    + "'priceHierarchies.priceByCurrency.priceInfoList.messageId': 0,"
                    + "'priceByCurrency':0"
                    + "}}";

        } else if ( StringUtils.equals(priceRequest.getQueryType() , PriceConstants.COSTPRICE)) {
            dbQuery = "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
            priceRequest.setAllowDiskUse("false");
        }
        priceRequest.setDbQuery(dbQuery);
    }
}

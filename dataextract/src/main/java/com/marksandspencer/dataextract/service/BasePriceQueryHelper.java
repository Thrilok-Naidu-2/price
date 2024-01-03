package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.PriceEnums;

/**
 * This class is used to store all the common aggregation stages being used in price aggregation query.
 */
public class BasePriceQueryHelper {
    
    private String mapVal = "'$map': {";

    private String inVal = "'in': {";

    private String gteDate = "'$gte': new ISODate('" ;

    private String lteDate = "'$lte': new ISODate('";

    private String priceHierarchies = "'priceHierarchies': {" ;

    private String projectVal = "{'$project': {";

    private String inputPriceHierarchy = "'input': '$priceHierarchies'," ;

    
    private static final String EMPTY_STORE_PRICE_FILTER_STAGES = "{'$unwind':'$priceHierarchies'}#"
            + "{'$unwind':'$priceHierarchies.priceByCurrency'}#"
            + "{'$match':{'priceHierarchies.priceByCurrency.priceInfoList':{'$ne':[]}}}#"
            + "{'$group':{'_id':{'_id':'$productId','level':'$priceHierarchies.level','nodeId':'$priceHierarchies.nodeId','sapSiteCode':'$priceHierarchies.sapSiteCode'},'priceByCurrency':{'$addToSet':'$priceHierarchies.priceByCurrency'}}}#"
            + "{'$project':{'productId':'$_id._id','priceHierarchies.level':'$_id.level','priceHierarchies.nodeId':'$_id.nodeId','priceHierarchies.sapSiteCode':'$_id.sapSiteCode','priceHierarchies.priceByCurrency':'$priceByCurrency'}}#"
            + "{'$group':{'_id':'$productId','priceHierarchies':{'$addToSet':'$priceHierarchies'}}}#"
            + "{'$project': {'_id':0, 'productId':'$_id', 'priceHierarchies':'$priceHierarchies'}}";

    private static final String ID_FILTER_STAGE = "{'$project': {'_id':0}}";


    /**
     * This method return the match stage of aggretaion fpr priceByUnitOfPriceList field.
     * @return  String.
     */
    public String matchStageForPriceByUnitOfPriceList() {
        return "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#";
    }

    public String mapPriceInfoList(PriceEnums.PriceType priceType) {
        String collectionFieldName = priceType.fieldName();
        return  "'priceInfoList': {"
                + mapVal
                + "'input':'$$$this." + collectionFieldName + "',"
                + "'as':'" + collectionFieldName + "',"
                + inVal
                + "'unitOfPrice': '$$$priceByUnitOfPriceList.unitOfPrice',"
                + "'amount': '$$$" + collectionFieldName + ".amount',"
                + "'conditionType': '$$$" + collectionFieldName + ".conditionType',"
                + "'conditionTypeSap': '$$$" + collectionFieldName + ".conditionTypeSap',"

                + "'validFrom': {"
                + "'$dateToString': {"
                + "'format': '%Y-%m-%d',"
                + "'date': {'$add': ['$$$$" + collectionFieldName + ".validFrom', 3600000]}"
                + "}},"

                + "'validTo': {"
                + "'$dateToString': {"
                + "'format': '%Y-%m-%d',"
                + "'date': {'$add': ['$$$$" + collectionFieldName + ".validTo', 3600000]}"
                + "}},"

                + "'markdownIndicator': '$$$" + collectionFieldName + ".markdownIndicator',"
                + "'unitQty': '$$$" + collectionFieldName + ".unitQty',"
                + "'promotion': {'$cond':[{'$ne':['$$$" + collectionFieldName + ".promotion',null]},'$$$" + collectionFieldName + ".promotion','$$REMOVE']},"
                + "'averageAmount': {'$cond':[{'$ne':['$$$" + collectionFieldName + ".averageAmount',null]},'$$$" + collectionFieldName + ".averageAmount','$$REMOVE']},"
                + "'promotionDescription': {'$cond':[{'$ne':['$$$" + collectionFieldName + ".promotionDescription',null]},'$$$" + collectionFieldName + ".promotionDescription','$$REMOVE']},"
                + "'tprType': {'$cond':[{'$ne':['$$$" + collectionFieldName + ".tprType',null]},'$$$" + collectionFieldName + ".tprType','$$REMOVE']},"
                + "'tprDescription': {'$cond':[{'$ne':['$$$" + collectionFieldName + ".tprDescription',null]},'$$$" + collectionFieldName + ".tprDescription','$$REMOVE']},"
                + "'foodsLastRetailPrice': {'$cond':[{'$ne':['$$$" + collectionFieldName + ".foodsLastRetailPrice',null]},'$$$" + collectionFieldName + ".foodsLastRetailPrice','$$REMOVE']}"
                + "}}}";
    }

    public String mapPriceListByStartdate(String nodeId, String startDate, String endDate) {
        return "{" + "'$match' : {"
                + priceHierarchies
                + "'$elemMatch': {"
                + "'nodeId': {$eq:'" + nodeId + "'},"
                + "'$or': [{"
                + "'priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList.validFrom': {"
                + gteDate + startDate + "'),"
                + lteDate + endDate + "')"
                + "} },"
                + "{'priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList.validFrom': {"
                + gteDate + startDate + "'),"
                + lteDate + endDate + "')"
                + "}"
                + "}]"
                + "}"
                + "}"
                + "}}#"
                + "{'$unwind' : '$priceHierarchies'}#"
                + "{'$match' : {'priceHierarchies.nodeId' : {$eq :'" + nodeId + "'} } }#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList'}#"
                + "{'$match' : {'priceHierarchies.priceByUnitOfPriceList.active' : {$eq :true} } }#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency'}#"
                + "{'$project':{"
                + "'productId':'$_id',"
                + "'level':'$priceHierarchies.level',"
                + "'nodeId':'$priceHierarchies.nodeId',"
                + "'currency':'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency',"
                + "'vkp0AndVka0PriceInfoList': {'$concatArrays': ["
                + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList',"
                + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList'"
                + "]}"
                + "}}#"
                + "{'$unwind': '$vkp0AndVka0PriceInfoList'}#"
                + "{'$match': {"
                + "'vkp0AndVka0PriceInfoList.validFrom': {"
                + gteDate + startDate + "'),"
                + lteDate + endDate + "')"
                + "}"
                + "}}#"
                + "{'$project':{"
                + "'_id':0,"
                + "'productId':'$_id',"
                + "'level': '$level',"
                + "'nodeId': '$nodeId',"
                + "'currency': '$currency',"
                + "'validFrom':{ '$dateToString': { 'format': '%Y-%m-%d', 'date': '$vkp0AndVka0PriceInfoList.validFrom' } },"
                + "'validTo':{ '$dateToString': { 'format': '%Y-%m-%d', 'date': '$vkp0AndVka0PriceInfoList.validTo' } },"
                + "'conditionType': '$vkp0AndVka0PriceInfoList.conditionType',"
                + "'amount': '$vkp0AndVka0PriceInfoList.amount'"
                + "}}";
    }


    public String mapPriceByCurrency(PriceEnums.PriceType priceType) {
        return  "'priceByCurrency': {"
                + "'$arrayElemAt': [{"
                + mapVal
                + "'input': {'$filter':{'input':'$$$priceHierarchies.priceByUnitOfPriceList','cond':{'$eq':['$$$this.active',true]}}},"
                + "'as' :'priceByUnitOfPriceList',"
                + inVal
                + mapVal
                + "'input': '$$$priceByUnitOfPriceList.priceByCurrency',"
                + inVal
                + "'currency':'$$$this.currency',"
                + mapPriceInfoList(priceType)
                + "}}}}},0]}";
    }

    public String mapPriceHierarchy(PriceEnums.PriceType priceType) {
        return  priceHierarchies
                + mapVal
                + inputPriceHierarchy
                + "'as': 'priceHierarchies',"
                + inVal
                + "'level': '$$$priceHierarchies.level',"
                + "'nodeId': '$$$priceHierarchies.nodeId',"
                + "'sapSiteCode': {'$cond':[{'$eq':['$$$priceHierarchies.level','STORE']},'$$$priceHierarchies.sapSiteCode','$$REMOVE']},"
                + mapPriceByCurrency(priceType)
                + "}}}";
    }

    public String project(PriceEnums.PriceType priceType) {
        return projectVal
                + "'productId': '$_id',"
                + mapPriceHierarchy(priceType)
                + "}}#";
    }

    public String filterPriceHierarchyUsingNodeId(String filterCondition) {
        return projectVal
                + priceHierarchies
                + "'$filter': {"
                + inputPriceHierarchy
                + "'cond': " + filterCondition
                + "}}}}#";
    }

    public String filterPriceHierarchyUsingNodeIdAndLastUpdatedDate(final String filterConditionForNodeId, final String lastUpdateDateEs) {
        return projectVal
                + priceHierarchies
                + "'$filter': {"
                + inputPriceHierarchy
                + "'cond': {"
                + "'$and': ["
                + filterConditionForNodeId + ","
                + "{'$gte':['$$$this.lastUpdatedEs', new ISODate('" + lastUpdateDateEs + "')]}"
                + "]}}}}}#";
    }

    public String filterEmptyPricedProducts() {
        return "{'$match': {'priceHierarchies': {'$ne' : []}}}#";
    }

    public String exclusionProject(boolean includeStorePrice) {
        String additionalStages;
        if (includeStorePrice) {
            additionalStages = EMPTY_STORE_PRICE_FILTER_STAGES;
        } else {
            additionalStages = ID_FILTER_STAGE;
        }
        return "{'$match':{'priceHierarchies.priceByCurrency':{'$ne' :null}}}#" + additionalStages;
    }


}

package com.marksandspencer.dataextract.service;

/**
 * this class is used to store all the common aggregation stages being used in prie aggregation query.
 */
public class BasePriceQueryHelper {

    /**
     * this method return the match stage of aggretaion fpr priceByUnitOfPriceList field.
     * @return  String.
     */
    public String matchStageForPriceByUnitOfPriceList() {
        return "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#";
    }

    public String mapPriceInfoList() {
        return  "'priceInfoList': {"
                + "'$map': {"
                + "'input':'$$$this.mergedPriceInfoList',"
                + "'as':'mergedPriceInfoList',"
                + "'in': {"
                + "'unitOfPrice': '$$$priceByUnitOfPriceList.unitOfPrice',"
                + "'amount': '$$$mergedPriceInfoList.amount',"
                + "'conditionType': '$$$mergedPriceInfoList.conditionType',"
                + "'conditionTypeSap': '$$$mergedPriceInfoList.conditionTypeSap',"

                + "'validFrom': {"
                + "'$dateToString': {"
                + "'format': '%Y-%m-%d',"
                + "'date': {'$add': ['$$$$mergedPriceInfoList.validFrom', 3600000]}"
                + "}},"

                + "'validTo': {"
                + "'$dateToString': {"
                + "'format': '%Y-%m-%d',"
                + "'date': {'$add': ['$$$$mergedPriceInfoList.validTo', 3600000]}"
                + "}},"

                + "'markdownIndicator': '$$$mergedPriceInfoList.markdownIndicator',"
                + "'unitQty': '$$$mergedPriceInfoList.unitQty',"
                + "'promotion': {'$cond':[{'$ne':['$$$mergedPriceInfoList.promotion',null]},'$$$mergedPriceInfoList.promotion','$$REMOVE']},"
                + "'averageAmount': {'$cond':[{'$ne':['$$$mergedPriceInfoList.averageAmount',null]},'$$$mergedPriceInfoList.averageAmount','$$REMOVE']},"
                + "'promotionDescription': {'$cond':[{'$ne':['$$$mergedPriceInfoList.promotionDescription',null]},'$$$mergedPriceInfoList.promotionDescription','$$REMOVE']},"
                + "'tprType': {'$cond':[{'$ne':['$$$mergedPriceInfoList.tprType',null]},'$$$mergedPriceInfoList.tprType','$$REMOVE']},"
                + "'tprDescription': {'$cond':[{'$ne':['$$$mergedPriceInfoList.tprDescription',null]},'$$$mergedPriceInfoList.tprDescription','$$REMOVE']},"
                + "'foodsLastRetailPrice': {'$cond':[{'$ne':['$$$mergedPriceInfoList.foodsLastRetailPrice',null]},'$$$mergedPriceInfoList.foodsLastRetailPrice','$$REMOVE']}"
                + "}}}";
    }

    public String mapPriceListByStartdate(String nodeId, String startDate, String endDate) {
        return "{" + "'$match' : {"
                + "'priceHierarchies': {"
                + "'$elemMatch': {"
                + "'nodeId': {$eq:'" + nodeId + "'},"
                + "'$or': [{"
                + "'priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList.validFrom': {"
                + "'$gte': new ISODate('" + startDate + "'),"
                + "'$lte': new ISODate('" + endDate + "')"
                + "} },"
                + "{'priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList.validFrom': {"
                + "'$gte': new ISODate('" + startDate + "'),"
                + "'$lte': new ISODate('" + endDate + "')"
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
                + "'$gte': new ISODate('" + startDate + "'),"
                + "'$lte': new ISODate('" + endDate + "')"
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


    public String mapPriceByCurrency() {
        return  "'priceByCurrency': {"
                + "'$arrayElemAt': [{"
                + "'$map': {"
                + "'input': {'$filter':{'input':'$$$priceHierarchies.priceByUnitOfPriceList','cond':{'$eq':['$$$this.active',true]}}},"
                + "'as' :'priceByUnitOfPriceList',"
                + "'in': {"
                + "'$map': {"
                + "'input': '$$$priceByUnitOfPriceList.priceByCurrency',"
                + "'in': {"
                + "'currency':'$$$this.currency',"
                + mapPriceInfoList()
                + "}}}}},0]}";
    }

    public String mapPriceHierarchy() {
        return  "'priceHierarchies': {"
                + "'$map': {"
                + "'input': '$priceHierarchies',"
                + "'as': 'priceHierarchies',"
                + "'in': {"
                + "'level': '$$$priceHierarchies.level',"
                + "'nodeId': '$$$priceHierarchies.nodeId',"
                + "'sapSiteCode': {'$cond':[{'$eq':['$$$priceHierarchies.level','STORE']},'$$$priceHierarchies.sapSiteCode','$$REMOVE']},"
                + mapPriceByCurrency()
                + "}}}";
    }

    public String project() {
        return  "{'$project': {"
                + "'productId': '$_id',"
                + mapPriceHierarchy()
                + "}}#";
    }

    public String filterPriceHierarchyUsingNodeId(String filterCondition) {
        return  "{'$project': {"
                + "'priceHierarchies': {"
                + "'$filter': {"
                + "'input': '$priceHierarchies',"
                + "'cond': " + filterCondition
                + "}}}}#";
    }

    public String filterPriceHierarchyUsingNodeIdAndLastUpdatedDate(final String filterConditionForNodeId, final String lastUpdateDateEs) {
        return  "{'$project': {"
                + "'priceHierarchies': {"
                + "'$filter': {"
                + "'input': '$priceHierarchies',"
                + "'cond': {"
                + "'$and': ["
                + filterConditionForNodeId + ","
                + "{'$gte':['$$$this.lastUpdatedEs', new ISODate('" + lastUpdateDateEs + "')]}"
                + "]}}}}}#";
    }

    public String exclusionProject() {
        return "{'$match':{'priceHierarchies.priceByCurrency':{'$ne' :null}}}#{"
                + "'$project': {"
                + "'_id':0"
                + "}}";
    }


}

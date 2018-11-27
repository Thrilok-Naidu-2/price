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
                + "'unitQty': '$$$mergedPriceInfoList.unitQty'"
                + "}}}";
    }


    public String mapPriceListByStartDateProjection(String nodeId) {

        return  "{'$project': {"
                + "'priceHierarchies': {"
                + "'$filter': {"
                + "'input': '$priceHierarchies',"
                + "as: 'item',"
                + "cond: { $eq: [ '$$item.nodeId', '1000' ] }"
                + "}}}}#";
    }


    //query for priceListbyStartDate End point
    public String mapPriceListByStartdate(String nodeId, String startDate, String endDate) {
        return  "{'$match' : {'priceHierarchies.nodeId' : {$eq :'" + nodeId + "'} } }#"
                + "{'$unwind' : '$priceHierarchies'}#"
                + "{'$match' : {'priceHierarchies.nodeId' : {$eq :'" + nodeId + "'} } }#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList'}#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency'}#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList'}#"
                + "{'$match' :  {'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.validFrom': {"
                + "$gte: new ISODate('" + startDate + "'),"
                + "$lte: new ISODate('" + endDate + "')"
                + "    } } }#"
                + "{'$project' : {"
                + "'_id':0,"
                + "'productId':'$_id',"
                + "'level':'$priceHierarchies.level',"
                + "'nodeId':'$priceHierarchies.nodeId',"
                + "'currency':'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency',"
                + "'validFrom':{ '$dateToString': { 'format': '%Y-%m-%d', 'date': '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.validFrom' } },"
                + "'validTo':{ '$dateToString': { 'format': '%Y-%m-%d', 'date': '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.validTo' } },"
                + "'conditionType':'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.conditionType',"
                + "'amount':'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.amount'"
                + "}"
                + "}";
    }

    /*public String matchValidFromDate(String startDate, String endDate) {
        return  "{'$unwind' : '$priceHierarchies'}#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList'}#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency'}#"
                + "{'$unwind' : '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList'}#"
                +"{'$match' :  {'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.validFrom': {"
                + "$gte: new ISODate('" + startDate + "'),"
                + "$lte: new ISODate('" + endDate + "')"
                + "    } } }#";
    }

    public String matchnodeId(String nodeId) {
        return "{'$match':{'priceHierarchies.nodeId':'" + nodeId + "'}}#";
    }

    public String projectPriceListByStartDate() {
        return  "{'$project' : {"
                + "'_id':0,"
                + "'productId':'$_id',"
                + "'level':'$priceHierarchies.level',"
                + "'nodeId':'$priceHierarchies.nodeId',"
                + "'currency':'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.currency',"
                + "'validFrom':{ '$dateToString': { 'format': '%Y-%m-%d', 'date': '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.validFrom' } },"
                + "'validTo':{ '$dateToString': { 'format': '%Y-%m-%d', 'date': '$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.validTo' } },"
                + "'conditionType':'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.conditionType',"
                + "'amount':'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.amount',"
                + "}"
                + "}";
    }*/

    public String mapPriceByCurrency() {
        return  "'priceByCurrency': {"
                + "'$arrayElemAt': [{"
                + "'$map': {"
                + "'input': '$$$priceHierarchies.priceByUnitOfPriceList',"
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

    public String filterPriceHierarchyUsingNodeIdAndLastUpdatedDate(final String filterConditionForNodeId, final String lastUpdateDate) {
        return  "{'$project': {"
                + "'priceHierarchies': {"
                + "'$filter': {"
                + "'input': '$priceHierarchies',"
                + "'cond': {"
                + "'$and': ["
                + filterConditionForNodeId + ","
                + "{'$gte':['$$$this.lastUpdated', new ISODate('" + lastUpdateDate + "')]}"
                + "]}}}}}#";
    }

    public String exclusionProject() {
        return "{"
                + "'$project': {"
                + "'_id':0"
                + "}}";
    }


}

package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.PriceEnums;

public class QueryFactory {

    public static String getQueryForPriceListId(String priceListId, PriceEnums.PriceType priceType) {
        String fieldName = priceType.fieldName();
        String dbQueryForPriceListId = "{'$match':{'priceHierarchies.nodeId':'" + priceListId + "'}}#"
                  + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"
                  + "{'$project': {'priceHierarchies': {"
                  + "'$filter': {"
                  + "'input': '$priceHierarchies',"
                  + "'cond': {"
                  + "'$in': ['$$$this.nodeId', ['" + priceListId + "']]"
                  + "}}}}}#"
                  + "{'$project': {'productId': '$_id',"
                  + "'priceHierarchies': {'$map': {"
                  + "'input': '$priceHierarchies','as': 'priceHierarchies','in': {"
                  + "'level': '$$$priceHierarchies.level',"
                  + "'nodeId': '$$$priceHierarchies.nodeId',"
                  + "'sapSiteCode': {'$cond':[{'$eq':['$$$priceHierarchies.level','STORE']},'$$$priceHierarchies.sapSiteCode','$$REMOVE']},"
                  + "'priceByCurrency': {"
                  + "'$arrayElemAt': [{'$map': {"
                  + "'input': {'$filter':{'input':'$$$priceHierarchies.priceByUnitOfPriceList','cond':{'$eq':['$$$this.active',true]}}},'as' :'priceByUnitOfPriceList','in': {'$map': {"
                  + "'input': '$$$priceByUnitOfPriceList.priceByCurrency','in': {"
                  + "'currency':'$$$this.currency',"
                  + "'priceInfoList': {'$map': {"
                  + "'input':'$$$this." + fieldName + "',"
                  + "'as':'" + fieldName + "','in': {"
                  + "'unitOfPrice': '$$$priceByUnitOfPriceList.unitOfPrice',"
                  + "'amount': '$$$" + fieldName + ".amount',"
                  + "'conditionType': '$$$" + fieldName + ".conditionType',"
                  + "'conditionTypeSap': '$$$" + fieldName + ".conditionTypeSap',"
                  + "'validFrom': {'$dateToString': {'format': '%Y-%m-%d','date': {'$add': ['$$$$" + fieldName + ".validFrom', 3600000]}}},"
                  + "'validTo': {'$dateToString': {'format': '%Y-%m-%d','date': {'$add': ['$$$$" + fieldName + ".validTo', 3600000]}}},"
                  + "'markdownIndicator': '$$$" + fieldName + ".markdownIndicator','unitQty': '$$$" + fieldName + ".unitQty',"
                  + "'promotion': {'$cond':[{'$ne':['$$$" + fieldName + ".promotion',null]},'$$$" + fieldName + ".promotion','$$REMOVE']},"
                  + "'averageAmount': {'$cond':[{'$ne':['$$$" + fieldName + ".averageAmount',null]},'$$$" + fieldName + ".averageAmount','$$REMOVE']},"
                  + "'promotionDescription': {'$cond':[{'$ne':['$$$" + fieldName + ".promotionDescription',null]},'$$$" + fieldName + ".promotionDescription','$$REMOVE']},"
                  + "'tprType': {'$cond':[{'$ne':['$$$" + fieldName + ".tprType',null]},'$$$" + fieldName + ".tprType','$$REMOVE']},"
                  + "'tprDescription': {'$cond':[{'$ne':['$$$" + fieldName + ".tprDescription',null]},'$$$" + fieldName + ".tprDescription','$$REMOVE']},"
                  + "'foodsLastRetailPrice': {'$cond':[{'$ne':['$$$" + fieldName + ".foodsLastRetailPrice',null]},'$$$" + fieldName + ".foodsLastRetailPrice','$$REMOVE']}"
                  + "}}}}}}}},0]}}}}}}#"
                  + "{'$match':{'priceHierarchies.priceByCurrency':{'$ne' :null}}}#{'$project': {"
                  + "'_id':0"
                  + "}}";
        return dbQueryForPriceListId;
    }

    public static String getQueryForPriceListIdAndStoreId(String nodeIds) {
        String dbQueryForPriceListId = "{'$match':{'priceHierarchies.nodeId': { '$in':[" + nodeIds + "]}}}#"
                + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"
                + "{'$project': {'priceHierarchies': {"
                + "'$filter': {"
                + "'input': '$priceHierarchies',"
                + "'cond': {"
                + "'$in': ['$$$this.nodeId', [" + nodeIds + "]]"
                + "}}}}}#"
                + "{'$project': {'productId': '$_id',"
                + "'priceHierarchies': {'$map': {"
                + "'input': '$priceHierarchies','as': 'priceHierarchies','in': {"
                + "'level': '$$$priceHierarchies.level',"
                + "'nodeId': '$$$priceHierarchies.nodeId',"
                + "'sapSiteCode': {'$cond':[{'$eq':['$$$priceHierarchies.level','STORE']},'$$$priceHierarchies.sapSiteCode','$$REMOVE']},"
                + "'priceByCurrency': {"
                + "'$arrayElemAt': [{'$map': {"
                + "'input': {'$filter':{'input':'$$$priceHierarchies.priceByUnitOfPriceList','cond':{'$eq':['$$$this.active',true]}}},'as' :'priceByUnitOfPriceList','in': {'$map': {"
                + "'input': '$$$priceByUnitOfPriceList.priceByCurrency','in': {"
                + "'currency':'$$$this.currency',"
                + "'priceInfoList': {'$map': {"
                + "'input':'$$$this.mergedPriceInfoList',"
                + "'as':'mergedPriceInfoList','in': {"
                + "'unitOfPrice': '$$$priceByUnitOfPriceList.unitOfPrice',"
                + "'amount': '$$$mergedPriceInfoList.amount',"
                + "'conditionType': '$$$mergedPriceInfoList.conditionType',"
                + "'conditionTypeSap': '$$$mergedPriceInfoList.conditionTypeSap',"
                + "'validFrom': {'$dateToString': {'format': '%Y-%m-%d','date': {'$add': ['$$$$mergedPriceInfoList.validFrom', 3600000]}}},"
                + "'validTo': {'$dateToString': {'format': '%Y-%m-%d','date': {'$add': ['$$$$mergedPriceInfoList.validTo', 3600000]}}},"
                + "'markdownIndicator': '$$$mergedPriceInfoList.markdownIndicator','unitQty': '$$$mergedPriceInfoList.unitQty',"
                + "'promotion': {'$cond':[{'$ne':['$$$mergedPriceInfoList.promotion',null]},'$$$mergedPriceInfoList.promotion','$$REMOVE']},"
                + "'averageAmount': {'$cond':[{'$ne':['$$$mergedPriceInfoList.averageAmount',null]},'$$$mergedPriceInfoList.averageAmount','$$REMOVE']},"
                + "'promotionDescription': {'$cond':[{'$ne':['$$$mergedPriceInfoList.promotionDescription',null]},'$$$mergedPriceInfoList.promotionDescription','$$REMOVE']},"
                + "'tprType': {'$cond':[{'$ne':['$$$mergedPriceInfoList.tprType',null]},'$$$mergedPriceInfoList.tprType','$$REMOVE']},"
                + "'tprDescription': {'$cond':[{'$ne':['$$$mergedPriceInfoList.tprDescription',null]},'$$$mergedPriceInfoList.tprDescription','$$REMOVE']},"
                + "'foodsLastRetailPrice': {'$cond':[{'$ne':['$$$mergedPriceInfoList.foodsLastRetailPrice',null]},'$$$mergedPriceInfoList.foodsLastRetailPrice','$$REMOVE']}"
                + "}}}}}}}},0]}}}}}}#"
                + "{'$match':{'priceHierarchies.priceByCurrency':{'$ne' :null}}}#"
                + "{'$unwind':'$priceHierarchies'}#"
                + "{'$unwind':'$priceHierarchies.priceByCurrency'}#"
                + "{'$match':{'priceHierarchies.priceByCurrency.priceInfoList':{'$ne':[]}}}#"
                + "{'$group':{'_id':{'_id':'$productId','level':'$priceHierarchies.level','nodeId':'$priceHierarchies.nodeId','sapSiteCode':'$priceHierarchies.sapSiteCode'},'priceByCurrency':{'$addToSet':'$priceHierarchies.priceByCurrency'}}}#"
                + "{'$project':{'productId':'$_id._id','priceHierarchies.level':'$_id.level','priceHierarchies.nodeId':'$_id.nodeId','priceHierarchies.sapSiteCode':'$_id.sapSiteCode','priceHierarchies.priceByCurrency':'$priceByCurrency'}}#"
                + "{'$group':{'_id':'$productId','priceHierarchies':{'$addToSet':'$priceHierarchies'}}}#"
                + "{'$project': {'_id':0, 'productId':'$_id', 'priceHierarchies':'$priceHierarchies'}}";
        return dbQueryForPriceListId;
    }

    public static String getCostPriceQuery() {
        return "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
    }
}

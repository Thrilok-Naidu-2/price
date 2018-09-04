package com.marksandspencer.dataextract.testdata;

public class QueryFactory {

    public static String getQueryForPriceListId(String priceListId) {
        String dbQueryForPriceListId = "{"
                  + "'$match':{'priceHierarchies.nodeId':'" + priceListId + "'}}#"
                  + "{'$unwind':'$priceHierarchies'}#"
                  + "{'$match':{'priceHierarchies.nodeId':'" + priceListId + "'}}#"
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
                  + "'date': '$$$$priceInfoList.validFrom',"
                  + "'timezone': 'Europe/London'"
                  + "}},"

                  + "'validTo': {"
                  + "'$dateToString': {"
                  + "'format': '%Y-%m-%d',"
                  + "'date': '$$$priceInfoList.validTo',"
                  + "'timezone': 'Europe/London'"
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

        return dbQueryForPriceListId;
    }

    public static String getQueryForPriceListIdAndStoreId(String priceListId) {
        String dbQueryForPriceListIdAndStoreId = "{"
                + "'$match':{'priceHierarchies.nodeId': { '$in':['" + priceListId + "']}}}#"
                + "{'$unwind':'$priceHierarchies'}#"
                + "{'$match':{'priceHierarchies.nodeId': { '$in':['" + priceListId + "']}}}#"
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
                + "'date': '$$$$priceInfoList.validFrom',"
                + "'timezone': 'Europe/London'"
                + "}},"

                + "'validTo': {"
                + "'$dateToString': {"
                + "'format': '%Y-%m-%d',"
                + "'date': '$$$priceInfoList.validTo',"
                + "'timezone': 'Europe/London'"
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

        return dbQueryForPriceListIdAndStoreId;
    }

    public static String getCostPriceQuery() {
        return "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
    }
}

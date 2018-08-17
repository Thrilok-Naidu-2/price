package com.marksandspencer.dataextract.service;


import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;
import org.apache.commons.lang3.StringUtils;

public class ParallelPriceQueryHelper {


    /** Sets the dbquery (to be passed to the aci container)based on query type in the Pricerequest.
     * @param priceRequest Input pricerequest
     */
    public void getDbQueryAndUpdate(final PriceRequest priceRequest ) {
        String dbQuery = null;
        if (StringUtils.equals(priceRequest.getQueryType() , PriceConstants.PRICELISTID) && !priceRequest.isStorePrice()) {
            priceRequest.setAllowDiskUse("true");
            dbQuery = "{"
                    + "'$unwind':'$priceHierarchies'}#"
                    + "{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getPriceListId() + "'}}#"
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
        } else  if (StringUtils.equals(priceRequest.getQueryType() , PriceConstants.PRICELISTID) && priceRequest.isStorePrice()) {
            priceRequest.setAllowDiskUse("true");
            dbQuery = "{"
                    + "'$lookup': {"
                    + "'from' : 'Cache_GLN_PriceList',"
                    + "'pipeline': [ { '$match' : {'value':'" + priceRequest.getPriceListId() + "'}}],"
                    + "'as': 'GLN_PriceList'"
                    + "}}#"
                    + "{'$unwind':'$GLN_PriceList'}#"
                    + "{'$lookup' : {"
                    + "'from': 'Cache_GLN_SAPSiteCode',"
                    + "'localField': 'GLN_PriceList._id',"
                    + "'foreignField': '_id',"
                    + "'as': 'GLN_SAPSiteCode'"
                    + "}}#"
                    + "{'$unwind':'$GLN_SAPSiteCode'}#"
                    + "{'$unwind':'$priceHierarchies'}#"
                    + "{'$match':"
                    + "{'$expr':{"
                    + "'$or':[{'$eq':["
                    + "'$priceHierarchies.nodeId', '$GLN_SAPSiteCode.value']},"
                    + "{'$eq':['$priceHierarchies.nodeId', '$GLN_PriceList.value']}]}}}#"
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
                    + "'conditonType': '$$$priceInfoList.conditonType',"
                    + "'conditonTypeSap': '$$$priceInfoList.conditonTypeSap',"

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

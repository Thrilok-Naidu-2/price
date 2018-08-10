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
        if (StringUtils.equals(priceRequest.getQueryType() , PriceConstants.PRICELISTID)) {
            priceRequest.setAllowDiskUse("true");
            dbQuery = "{"
                    + "'$unwind':'$priceHierarchies'}#"
                    + "{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getPriceListId() + "'}}#"
                    + "{'$unwind':'$priceHierarchies.priceByUnitOfPriceList'}#"
                    + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"

                    + "{'$addFields': {"
                    + "'productId': '$_id',"
                    + "'priceHierarchies.unitOfPrice':'$priceHierarchies.priceByUnitOfPriceList.unitOfPrice',"
                    + "'priceByCurrency': {"
                    + "'$arrayElemAt': ["
                    + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
                    + "]"
                    + "}}"
                    + "}#"

                    + "{'$addFields':{'priceByCurrency.priceInfoList': '$priceHierarchies.priceByCurrency.mergedPriceInfoList'}}#"

                    + "{'$addFields': {"
                    + "'priceByCurrency.priceInfoList': {"
                    + "'$map': {"
                    + "'input':'$priceByCurrency.mergedPriceInfoList',"
                    + "'as':'priceInfoList',"
                    + "'in': {"
                    + "'amount': '$$priceInfoList.amount',"
                    + "'conditonType': '$$priceInfoList.conditonType',"
                    + "'conditonTypeSap': '$$priceInfoList.conditonTypeSap',"

                    + "'validFrom': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$$priceInfoList.validFrom'"
                    + "}},"

                    + "'validTo': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$$priceInfoList.validTo'"
                    + "}},"

                    + "'markdownIndicator': '$$priceInfoList.markdownIndicator',"
                    + "'unitQty': '$$priceInfoList.unitQty'"

                    + "}}}}}#"

                    + "{'$group': {"
                    + "'_id':'$productId',"
                    + "'priceHierarchies':{'$push':'$priceHierarchies'},"
                    + "'priceByCurrency':{'$push':'$priceByCurrency'},"
                    + "}},"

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
        }  else if ( StringUtils.equals(priceRequest.getQueryType() , PriceConstants.COSTPRICE)) {
            dbQuery = "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
            priceRequest.setAllowDiskUse("false");
        }
        priceRequest.setDbQuery(dbQuery);
    }
}

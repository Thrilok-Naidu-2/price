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
            dbQuery = "{"
                    + "'$unwind':'$priceHierarchies'}#"
                    + "{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getPriceListId() + "'}}#"
                    + "{'$unwind':'$priceHierarchies.priceByUnitOfPriceList'}#"
                    + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"
                    + "{'$addFields': {"
                    + "'productId': '$_id',"
                    + "'priceHierarchies.priceByCurrency': {"
                    + "'$arrayElemAt': ["
                    + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
                    + "]"
                    + "}}"
                    + "}#"
                    + "{'$addFields':{'priceHierarchies.priceByCurrency.priceInfoList': '$priceHierarchies.priceByCurrency.mergedPriceInfoList'}}#"
                    + "{'$unwind':'$priceHierarchies.priceByCurrency.priceInfoList'}#"
                    + "{'$addFields': {"
                    + "'priceHierarchies.priceByCurrency.priceInfoList.validFrom': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$priceHierarchies.priceByCurrency.priceInfoList.validFrom'"
                    + "}}}}#"

                    + "{'$addFields': {"
                    + "'priceHierarchies.priceByCurrency.priceInfoList.validTo': {"
                    + "'$dateToString': {"
                    + "'format': '%Y-%m-%d',"
                    + "'date': '$priceHierarchies.priceByCurrency.priceInfoList.validTo'"
                    + "}}}}#"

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
                    + "'priceHierarchies.priceByCurrency.priceInfoList.lastUpdated': 0"
                    + "}}";
        }  else if ( StringUtils.equals(priceRequest.getQueryType() , PriceConstants.COSTPRICE)) {
            dbQuery = "{'$project':{'_id':0,'productId':'$_id','UPC':1,'costPrices':1}}";
        }
        priceRequest.setDbQuery(dbQuery);
    }
}

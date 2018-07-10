package com.marksandspencer.dataextract.service;


import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;

public class ParallelPriceQueryHelper {

    // Gets the url to be updated in db by the input query
    public String getUrl(final PriceRequest priceRequest) {
        if ( priceRequest.getQueryType().equals(PriceConstants.PRICELISTID)) {
            return "/api/prices/v1/dataextract/pricelist?priceListId=" + priceRequest.getPriceListId();
        }
        return null;
    }

    //Gets the dbquery to be passed to the aci container
    public String getDbQuery(final PriceRequest priceRequest ) {
        if ( priceRequest.getQueryType().equals(PriceConstants.PRICELISTID)) {
            return "{'$unwind':'$priceHierarchies'},{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getPriceListId() + "'}},{'$addFields':{'productId':'$_id'}},"
                    + "{'$project':{'_id':0}},{'$project':{'_class':0}},{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList':0}},"
                    + "{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList':0}}";
        }
        return null;
    }
}

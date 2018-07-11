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
            dbQuery = "{'$unwind':'$priceHierarchies'},{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getPriceListId() + "'}},{'$addFields':{'productId':'$_id'}},"
                    + "{'$project':{'_id':0}},{'$project':{'_class':0}},{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList':0}},"
                    + "{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList':0}}";
        }
        priceRequest.setDbQuery(dbQuery);
    }
}

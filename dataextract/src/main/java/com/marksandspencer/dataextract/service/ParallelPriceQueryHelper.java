package com.marksandspencer.dataextract.service;


import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;

public class ParallelPriceQueryHelper {


    /** Place holder for future use.  Gets the url to be updated in db based on query type.
     * @param priceRequest Input pricerequest
     * @return String url
     */
    public String getUrl(final PriceRequest priceRequest) {
        if ( priceRequest.getQueryType().equals(PriceConstants.PRICELISTID)) {
            return "/api/prices/v1/dataextract/pricelist?priceListId=" + priceRequest.getPriceListId();
        }
        return null;
    }

    /** Place holder for future use. Gets the dbquery to be passed to the aci container based on query type.
     * @param priceRequest Input pricerequest
     * @return String dbQuery
     */
    public String getDbQuery(final PriceRequest priceRequest ) {
        if ( priceRequest.getQueryType().equals(PriceConstants.PRICELISTID)) {
            return "{'$unwind':'$priceHierarchies'},{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getPriceListId() + "'}},{'$addFields':{'productId':'$_id'}},"
                    + "{'$project':{'_id':0}},{'$project':{'_class':0}},{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList':0}},"
                    + "{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList':0}}";
        }
        return null;
    }


    /** Sets the url (to be updated in db) based on query type  in the Pricerequest.
     * @param priceRequest Input pricerequest
     */
    public void setUrl(final PriceRequest priceRequest) {
        String url = null;
        if ( priceRequest.getQueryType().equals(PriceConstants.PRICELISTID)) {
            url = "/api/prices/v1/dataextract/pricelist?priceListId=" + priceRequest.getPriceListId();
        }
        priceRequest.setUrl(url);
    }

    /** Sets the dbquery (to be passed to the aci container)based on query type in the Pricerequest.
     * @param priceRequest Input pricerequest
     */
    public void setDbQuery(final PriceRequest priceRequest ) {
        String dbQuery = null;
        if ( priceRequest.getQueryType().equals(PriceConstants.PRICELISTID)) {
            dbQuery = "{'$unwind':'$priceHierarchies'},{'$match':{'priceHierarchies.nodeId':'" + priceRequest.getPriceListId() + "'}},{'$addFields':{'productId':'$_id'}},"
                    + "{'$project':{'_id':0}},{'$project':{'_class':0}},{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList':0}},"
                    + "{'$project':{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList':0}}";
        }
        priceRequest.setDbQuery(dbQuery);
    }
}

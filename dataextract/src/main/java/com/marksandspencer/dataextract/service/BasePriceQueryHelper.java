package com.marksandspencer.dataextract.service;

/**
 * this class is used to store all the common aggregation stages being used in prie aggregation query.
 */
public class BasePriceQueryHelper {

    /**
     * this method is used return Mongo unwind stage of Aggregation.
     * @param arrayFieldName String.
     * @return  String.
     */
    public String unwindStage(String arrayFieldName) {
        return "{'$unwind':'$" + arrayFieldName + "'}#";
    }

    /**
     * this method return the match stage of aggretaion fpr priceByUnitOfPriceList field.
     * @return  String.
     */
    public String matchStageForPriceByUnitOfPriceList() {
        return "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#";
    }

    /**
     * (addFields stage of aggretaion )method is used to move the pricecurrency field to top positon/layer along with priceHierarchy.
     * @return  String.
     */
    public String addFieldsStageForPriceCurrency() {
        return  "{'$addFields': {"
                + "'priceByCurrency': {"
                + "'$arrayElemAt': ["
                + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
                + "]"
                + "}}"
                + "}#";
    }

    /**
     * addFields stage of aggretaion  is used to position the priceinfolist and format the datetime field as per the schema.
     * @return  String.
     */
    public String addFieldStageForPriceInfoList() {
        return  "{'$addFields': {"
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

                + "}}}}}#";
    }

    /**
     * the group stage method is used to group the field which will rewind all the unwinded arrays.
     * @return  String.
     */
    public String groupStage() {
        return "{'$group': {"
                + "'_id':'$_id',"
                + "'priceHierarchies':{'$push':'$priceHierarchies'},"
                + "'priceByCurrency':{'$push':'$priceByCurrency'}"
                + "}}#";
    }

    /**
     * this method is used to reposition all the fields as per the schema once the grouping/rewind is done.
     * @return  String.
     */
    public String addFieldsStageForPriceCurrencyAndProductId() {
        return "{'$addFields':{'priceHierarchies.priceByCurrency': '$priceByCurrency','productId':'$_id'}}#";
    }

    /**
     * Project stage method is iused to remove all the unnecessary fields as per schema/domain model.
     * @return String
     */
    public String projectStage() {
        return "{'$project': {"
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
    }


}

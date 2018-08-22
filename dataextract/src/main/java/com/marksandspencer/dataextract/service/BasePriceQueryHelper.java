package com.marksandspencer.dataextract.service;

public class BasePriceQueryHelper {

    public String unwindStage(String arrayFieldName) {
        return "{'$unwind':'$" + arrayFieldName + "'}#";
    }

    public String matchStageForPriceByUnitOfPriceList() {
        return "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#";
    }

    public String addFieldsStageForPriceCurrency() {
        return  "{'$addFields': {"
                + "'priceByCurrency': {"
                + "'$arrayElemAt': ["
                + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
                + "]"
                + "}}"
                + "}#";
    }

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
                + "'date': '$$$$priceInfoList.validFrom'"
                + "}},"

                + "'validTo': {"
                + "'$dateToString': {"
                + "'format': '%Y-%m-%d',"
                + "'date': '$$$priceInfoList.validTo'"
                + "}},"

                + "'markdownIndicator': '$$$priceInfoList.markdownIndicator',"
                + "'unitQty': '$$$priceInfoList.unitQty'"

                + "}}}}}#";
    }

    public String groupStage() {
        return "{'$group': {"
                + "'_id':'$_id',"
                + "'priceHierarchies':{'$push':'$priceHierarchies'},"
                + "'priceByCurrency':{'$push':'$priceByCurrency'}"
                + "}}#";
    }

    public String addFieldsStageForPriceCurrencyAndProductId() {
        return "{'$addFields':{'priceHierarchies.priceByCurrency': '$priceByCurrency','productId':'$_id'}}#";
    }

    public String addFieldsStageForProductId() {
        return addFieldStage("productId", "_id");
    }

    public String addFieldsStageForPriceInfoList1() {
        return addFieldStage("priceHierarchies.priceByCurrency.priceInfoList", "priceHierarchies.priceByCurrency.mergedPriceInfoList");
    }

    private String addFieldStage(final String newField, final String oldField) {
        return  "{'$addFields': {'" + newField + "': '$" + oldField + "'}}#";
    }

    public String addFieldStageForValidFrom() {
        return addFieldsStageForDateFormat("priceHierarchies.priceByCurrency.priceInfoList.validFrom", "%Y-%m-%d");
    }

    public String addFieldStageForValidTo() {
        return addFieldsStageForDateFormat("priceHierarchies.priceByCurrency.priceInfoList.validTo", "%Y-%m-%d");
    }

    private String addFieldsStageForDateFormat(final String dateFieldName, final  String format) {
        return  "{'$addFields': {"
                + "'" + dateFieldName + "': {"
                + "'$dateToString': {"
                + "'format': '" + format + "',"
                + "'date': '$" + dateFieldName + "'"
                + "}}}}#";
    }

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

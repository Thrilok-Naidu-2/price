package com.marksandspencer.price.utility;

public class Constants {

    public static final String JSON_PRICE =  "Price{productId='123400', priceHierarchies=[PriceHierarchy{hierarchyType='OUTLET', "
            + "priceInfoList=[PriceInfo{validFrom='2017-04-08', validTo='2017-05-08', amount='10000', "
            + "priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}, "
            + "PriceInfo{validFrom='2017-05-08', validTo='2020-05-08', amount='10030', "
            + "priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}]}], "
            + "adminPrice=adminProduct{labelType=J}}";

    public static final String ACTUAL_JSON_PRICE =  "Price{productId='123400', priceHierarchies=[PriceHierarchy{hierarchyType='OUTLET', "
            + "priceInfoList=[PriceInfo{validFrom='2017-04-08', validTo='2017-05-08', amount='10000', "
            + "priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}, "
            + "PriceInfo{validFrom='2017-05-08', validTo='2020-05-08', amount='10030', "
            + "priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}]}], "
            + "adminPrice=adminProduct{labelType=J}}";

    public static final String JSON_PRICES = "[Price{productId='123400', priceHierarchies=[PriceHierarchy{hierarchyType='OUTLET', "
            + "priceInfoList=[PriceInfo{validFrom='2017-04-08', validTo='2017-05-08', "
            + "amount='10000', priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}, "
            + "PriceInfo{validFrom='2017-05-08', validTo='2020-05-08', amount='10030', priceTypeCondition='priceTypeIndicator', "
            + "currency='Euro', markdownIndicator='false'}]}], adminPrice=adminProduct{labelType=J}}, Price{productId='5678', "
            + "priceHierarchies=[PriceHierarchy{hierarchyType='OUTLET', priceInfoList=[PriceInfo{validFrom='2017-04-08', "
            + "validTo='2017-05-08', amount='10000', priceTypeCondition='priceTypeIndicator', currency='Euro', "
            + "markdownIndicator='false'}, PriceInfo{validFrom='2017-05-08', validTo='2020-05-08', amount='10030', "
            + "priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}]}], "
            + "adminPrice=adminProduct{labelType=J}}]";

    public static final String ACTUAL_JSON_PRICES = "[Price{productId='123400', priceHierarchies=[PriceHierarchy{hierarchyType='OUTLET', "
            + "priceInfoList=[PriceInfo{validFrom='2017-04-08', validTo='2017-05-08', "
            + "amount='10000', priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}, "
            + "PriceInfo{validFrom='2017-05-08', validTo='2020-05-08', amount='10030', priceTypeCondition='priceTypeIndicator', "
            + "currency='Euro', markdownIndicator='false'}]}], adminPrice=adminProduct{labelType=J}}, Price{productId='5678', "
            + "priceHierarchies=[PriceHierarchy{hierarchyType='OUTLET', priceInfoList=[PriceInfo{validFrom='2017-04-08', "
            + "validTo='2017-05-08', amount='10000', priceTypeCondition='priceTypeIndicator', currency='Euro', "
            + "markdownIndicator='false'}, PriceInfo{validFrom='2017-05-08', validTo='2020-05-08', amount='10030', "
            + "priceTypeCondition='priceTypeIndicator', currency='Euro', markdownIndicator='false'}]}], "
            + "adminPrice=adminProduct{labelType=J}}]";
}

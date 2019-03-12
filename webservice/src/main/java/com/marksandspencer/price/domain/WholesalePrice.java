package com.marksandspencer.price.domain;


import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getWholesalePriceCollectionName()}")
public class WholesalePrice extends Price {

}

package com.marksandspencer.dataextract.domain;

import org.springframework.data.mongodb.core.mapping.Document;

//@Document(collection = "#{applicationConfig.getRetailCollectionName()}")
@Document(collection = "Sean_Price_007")
public class RetailPrice extends Price {

}

package com.marksandspencer.dataextract.domain;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getRetailCollectionName()}")
public class RetailPrice extends Price {
}

package com.marksandspencer.dataextract.domain;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getWholesaleCollectionName()}")
public class WholesalePrice extends Price {

}

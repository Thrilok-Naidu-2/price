package com.marksandspencer.stacktest.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getWholesaleCollectionName()}")
public class WholesalePricePlaceholder {

    @Id
    private String productId;

}

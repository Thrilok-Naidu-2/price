package com.marksandspencer.extractor.domain.persistence;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class RetailPrice extends Price{

}

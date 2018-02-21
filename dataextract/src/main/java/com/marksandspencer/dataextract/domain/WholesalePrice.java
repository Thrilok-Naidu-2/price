package com.marksandspencer.dataextract.domain;

import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{applicationConfig.getWholesaleCollectionName}")
public class WholesalePrice extends Price {

}

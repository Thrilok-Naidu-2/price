package com.marksandspencer.extractor.domain.persistence.price;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.mongodb.core.mapping.Document;




@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)

@Document(collection = "#{@applicationConfig.getWholeSalePriceCollectionName()}")
public class WholeSalePrice extends Price {

}

package com.marksandspencer.extractor.domain.kafka;

import java.util.List;

public interface UnitOfPrice {

    String getUom();

    List<? extends PriceCondition> getConditions();

}

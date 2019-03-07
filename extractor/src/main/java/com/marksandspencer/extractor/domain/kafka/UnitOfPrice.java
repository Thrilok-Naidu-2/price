package com.marksandspencer.extractor.domain.kafka;

import java.util.List;

public interface UnitOfPrice {

    String getUom();

    String getUomConvNumerator();

    String getUomConvDenominator();

    List<? extends PriceCondition> getConditions();

}

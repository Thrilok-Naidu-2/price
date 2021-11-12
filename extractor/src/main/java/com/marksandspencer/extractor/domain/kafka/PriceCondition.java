package com.marksandspencer.extractor.domain.kafka;

import java.util.List;

public interface PriceCondition {

    String getConditionType();

    String getMarkdownIndicator();

    List<? extends PriceConditionValue> getConditionValues();

    String getValidFromDate();

    String getValidToDate();

    String getPromotion();

    String getPromotionDescription();

    String getPromotionDeactivationIndicator();

    String getTprType();

    String getTprDescription();

}

package com.marksandspencer.extractor.domain.kafka;

import java.util.List;

public interface PricedArticle {

    String getArticleNo();

    String getAssortmentListChangeIndicator();

    String getSiteNo();

    String getBaseUom();

    String getUnitTypeCode();

    List<? extends UnitOfPrice> getUoms();

    String getAssortmentListType();

}

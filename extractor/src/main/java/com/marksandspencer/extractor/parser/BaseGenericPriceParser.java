package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.domain.kafka.BasePriceMessage;
import com.marksandspencer.extractor.domain.kafka.PriceCondition;
import com.marksandspencer.extractor.domain.kafka.PriceConditionValue;
import com.marksandspencer.extractor.domain.kafka.PriceMessage;
import com.marksandspencer.extractor.domain.kafka.PricedArticle;
import com.marksandspencer.extractor.domain.kafka.UnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.ProductCatchweightCache;
import net.logstash.logback.encoder.org.apache.commons.lang.StringUtils;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public interface BaseGenericPriceParser<T extends BasePriceMessage> {
	List<Price> parse(T message);

}
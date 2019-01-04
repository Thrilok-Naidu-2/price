package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class PriceConstants {

	public static final Map<String, PriceEnums.ConditionType> conditionTypeMap;

	public static final String CURRENCY_GBP = "GBP";

	static {
		final Map<String, PriceEnums.ConditionType> conditionType = new HashMap<String, PriceEnums.ConditionType>();
		conditionType.put("VKP0", PriceEnums.ConditionType.RETAIL);
		conditionType.put("VKA0", PriceEnums.ConditionType.TPR);
		conditionType.put("ZMSP", PriceEnums.ConditionType.MinPrice);

		conditionTypeMap = Collections.unmodifiableMap(conditionType);
	}

}
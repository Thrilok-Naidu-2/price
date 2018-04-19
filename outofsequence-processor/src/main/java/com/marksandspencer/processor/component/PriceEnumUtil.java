package com.marksandspencer.processor.component;

import com.marksandspencer.processor.domain.persistence.PriceEnums;
import org.apache.commons.lang3.StringUtils;

public class PriceEnumUtil {

	public static PriceEnums.ConditionType parseConditionType(final String conditionType) {
		if (StringUtils.isBlank(conditionType) || PriceConstants.conditionTypeMap.get(conditionType) == null) {
			return PriceEnums.ConditionType.NOT_DEFINED;
		}
		return PriceConstants.conditionTypeMap.get(conditionType);
	}

	public static PriceEnums.UnitOfPrice parseUnitOfPrice(final String unitOfPrice) {
		if (StringUtils.isBlank(unitOfPrice)) {
			return PriceEnums.UnitOfPrice.NOT_DEFINED;
		}
		try {
			return PriceEnums.UnitOfPrice.fromValue(unitOfPrice);
		} catch (final IllegalArgumentException ex) {
			return PriceEnums.UnitOfPrice.UNKNOWN;
		}
	}

	public static PriceEnums.ConditionTypeSap parseConditionTypeSap(final String conditionTypeSap) {
		if (StringUtils.isBlank(conditionTypeSap)) {
			return PriceEnums.ConditionTypeSap.NOT_DEFINED;
		}
		return PriceEnums.ConditionTypeSap.fromValue(conditionTypeSap);

	}

	public static PriceEnums.AssortmentListIndicator parseAssortmentListChangeIndicator(final String assortmentListChangeIndicator) {
		if (StringUtils.isBlank(assortmentListChangeIndicator)) {
			return PriceEnums.AssortmentListIndicator.NOT_DEFINED;
		}
		return PriceEnums.AssortmentListIndicator.fromValue(assortmentListChangeIndicator);

	}
}
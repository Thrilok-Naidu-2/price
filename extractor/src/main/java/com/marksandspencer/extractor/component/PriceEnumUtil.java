package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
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
			return PriceEnums.UnitOfPrice.UNKNOWN;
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

	public static PriceEnums.TprType parseTprType(final String tprType) {
		if (StringUtils.isBlank(tprType)) {
			return PriceEnums.TprType.NOT_DEFINED;
		}
		try {
			return PriceEnums.TprType.fromValue(tprType);
		} catch (final IllegalArgumentException ex) {
			return PriceEnums.TprType.NOT_DEFINED;
		}
	}

	public static PriceEnums.TprDescription parseTprDescription(final String tprDesc) {
		if (StringUtils.isBlank(tprDesc)) {
			return PriceEnums.TprDescription.NOT_DEFINED;
		}
		try {
			return PriceEnums.TprDescription.fromValue(tprDesc);
		} catch (final IllegalArgumentException ex) {
			return PriceEnums.TprDescription.NOT_DEFINED;
		}
	}


}
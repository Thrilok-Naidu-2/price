package com.marksandspencer.price.utility;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.springframework.stereotype.Component;

import static com.marksandspencer.utils.enumconverters.EnumMapping.putEnumValues;

@Component
public class PriceEnumMapping implements EnumMapping {


	public void initializeEnumValues() {

		putEnumValues(PriceEnums.TprType.values());
		putEnumValues(PriceEnums.TprDescription.values());

	}

}

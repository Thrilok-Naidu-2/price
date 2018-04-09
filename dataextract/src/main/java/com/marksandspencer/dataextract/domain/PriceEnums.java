package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public class PriceEnums {
	public static final String NOT_DEFINED = "NotDefined";

	public enum UnitOfPrice {

		KGM("KGM"),
		EA("EA"),
		UNKNOWN("UNKNOWN"),
		NOT_DEFINED(PriceEnums.NOT_DEFINED);


		private String value;

		private static final Map<String, UnitOfPrice> CONSTANTS = new HashMap<String, UnitOfPrice>(3);

		static {
			for (UnitOfPrice unitOfPrice : values()) {
				CONSTANTS.put(unitOfPrice.value, unitOfPrice);
			}
		}

		UnitOfPrice(final String value) {
			this.value = value;
		}

		@JsonCreator
		public static UnitOfPrice fromValue(final String value) {
			final UnitOfPrice constant = CONSTANTS.get(value);
			if (constant == null) {
				throw new IllegalArgumentException(value);
			} else {
				return constant;
			}
		}

		@JsonValue
		public String value() {
			return value;
		}

		@Override
		public String toString() {
			return value;
		}
	}
}
package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

public enum TradeItemFormat {
	INNER_PACK("InnerPack"),
	OUTER_PACK("OuterPack"),
	DISPLAY_PACK("DisplayPack"),
	NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

	private String value;

	private static final Map<String, TradeItemFormat> CONSTANTS = new HashMap<String, TradeItemFormat>();

	static {
		for (TradeItemFormat c : values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	TradeItemFormat(final String value) {
		this.value = value;
	}

	/**
	 * Map the string values of TradeItemFormat types to the enum.
	 *
	 * @param value
	 * 		string name of the tradeItemFormat
	 * @return enum matching the TradeItemFormat tradeItemFormat
	 */
	@JsonCreator
	public static TradeItemFormat fromValue(final String value) {
		final TradeItemFormat constant = CONSTANTS.get(value);
		if (constant == null) {
			throw new IllegalArgumentException(value);
		} else {
			return constant;
		}
	}

	@Override
	public String toString() {
		return this.value;
	}

	@JsonValue
	public String value() {
		return this.value;
	}
}
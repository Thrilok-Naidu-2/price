package com.marksandspencer.extractor.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum HazardousMaterialDescriptionEnum {

	NAIL_POLISH("Nail Polish Class 3"),
	PERFUME("Perfume Class 3"),
	OXIDISING("Oxidising"),
	AEROSOL("Aerosol"),
	HARMFUL_IRRITANT("Harmful / Irritant"),
	HIGHLY_FLAMMABLE("Highly Flammable"),
	CORROSIVE("Corrosive"),
	LITHIUM_ION_BATTERIES("Lithium Ion batteries"),
	NOT_DEFINED("NotDefined");

	private String value;

	private static final Map<String, HazardousMaterialDescriptionEnum> CONSTANTS = new HashMap<>();

	static {
		for (HazardousMaterialDescriptionEnum c : values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	HazardousMaterialDescriptionEnum(final String value) {
		this.value = value;
	}

	/**
	 * Map the string values of HazardousMaterialNumber types to the enum.
	 *
	 * @param value
	 * 		string name of the HazardousMaterialNumber
	 * @return HazardousMaterialNumberDescription enum matching the HazardousMaterialNumber type
	 */
	@JsonCreator
	public static HazardousMaterialDescriptionEnum fromValue(String value) {
		HazardousMaterialDescriptionEnum constant = CONSTANTS.get(value);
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

package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum PriceHierarchy {

    OUTLET("OUTLET"),
    MAINCHAIN("MAINCHAIN");


    private String value;

    private static final Map<String, PriceHierarchy> CONSTANTS = new HashMap<String, PriceHierarchy>();

    static {
        for (PriceHierarchy c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    PriceHierarchy(final String value) {
        this.value = value.toUpperCase();
    }

    /**
     * Map the string values of PriceHierarchy to the enum.
     *
     * @param value
     * 		string name of the state
     * @return State enum matching the price hierarchy
     */
    @JsonCreator
    public static PriceHierarchy fromValue(final String value) {
        final PriceHierarchy constant = CONSTANTS.get(value.toUpperCase());
        if (constant == null) {
            throw new IllegalArgumentException(value);
        } else {
            return constant;
        }
    }

    @Override
    public String toString() {
        return this.value.toUpperCase();
    }

    @JsonValue
    public String value() {
        return this.value.toUpperCase();
    }
}

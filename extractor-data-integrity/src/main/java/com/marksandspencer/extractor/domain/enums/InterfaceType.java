package com.marksandspencer.extractor.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.HashMap;
import java.util.Map;

public enum InterfaceType {
    I0020("I0020"),
    I0036("I0036"),
    I0165("I0165"),
    I2789("I2789"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

    private String value;

    private static final Map<String, InterfaceType> CONSTANTS = new HashMap<String, InterfaceType>(9);

    static {
        for (InterfaceType c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    InterfaceType(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of InterfaceType types to the enum.
     *
     * @param value
     *         string name of the state
     * @return State enum matching the InterfaceType type
     */
    @JsonCreator
    public static InterfaceType fromValue(final String value) {
        final InterfaceType constant = CONSTANTS.get(value);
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
package com.marksandspencer.extractor.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
public enum RecordTypeEnum {

    TARIFF_01("TARIFF01"),
    TARIFF_02("TARIFF02"),
    TARIFF_03("TARIFF03"),
    NOT_DEFINED("NotDefined");

    private final String value;

    private static final Map<String, RecordTypeEnum> CONSTANTS = new HashMap<>();

    static {
        for (RecordTypeEnum c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    RecordTypeEnum(String value) {
        this.value = value;
    }

    @JsonCreator
    public static RecordTypeEnum fromValue(String value) {
        RecordTypeEnum constant = CONSTANTS.get(value);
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

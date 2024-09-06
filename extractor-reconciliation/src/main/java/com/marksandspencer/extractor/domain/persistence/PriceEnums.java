package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public class PriceEnums {
    public static final String NOT_DEFINED = "NotDefined";

    public enum AssortmentListType {
        ClothingAndHome("ClothingAndHome"),
        Foods("Foods"),
        Outlet("Outlet"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, AssortmentListType> CONSTANTS = new HashMap<>();

        static {
            for (AssortmentListType assortmentlisttype : values()) {
                CONSTANTS.put(assortmentlisttype.value, assortmentlisttype);
            }
        }

        AssortmentListType(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static AssortmentListType fromValue(final String value) {
            final AssortmentListType constant = CONSTANTS.get(value);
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
package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public class PriceEnums {
    public static final String NOT_DEFINED = "NotDefined";

    public enum Level {

        ORGANISATION("ORGANISATION"),
        PRICELIST("PRICELIST"),
        STORE("STORE");

        private String value;

        private static final Map<String, Level> CONSTANTS = new HashMap<String, Level>(3);

        static {
            for (Level l : values()) {
                CONSTANTS.put(l.value, l);
            }
        }

        Level(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static Level fromValue(final String value) {
            final Level constant = CONSTANTS.get(value);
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

    public enum ConditionType {

        RETAIL("Retail"),
        TPR("TPR"),
        MinPrice("MinPrice"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, ConditionType> CONSTANTS = new HashMap<String, ConditionType>(3);

        static {
            for (ConditionType conditionType : values()) {
                CONSTANTS.put(conditionType.value, conditionType);
            }
        }

        ConditionType(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static ConditionType fromValue(final String value) {
            final ConditionType constant = CONSTANTS.get(value);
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

    public enum ConditionTypeSap {

        VKA0("VKA0"),
        VKP0("VKP0"),
        ZMSP("ZMSP"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);


        private String value;

        private static final Map<String, ConditionTypeSap> CONSTANTS = new HashMap<String, ConditionTypeSap>(3);

        static {
            for (ConditionTypeSap conditionTypeSap : values()) {
                CONSTANTS.put(conditionTypeSap.value, conditionTypeSap);
            }
        }

        ConditionTypeSap(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static ConditionTypeSap fromValue(final String value) {
            final ConditionTypeSap constant = CONSTANTS.get(value);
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

    public enum UnitOfPrice {

        KGM("KGM"),
        EA("EA"),
        LTR("LTR"),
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

    public enum AssortmentListType {

        ClothingAndHome("ClothingAndHome"),
        Foods("Foods"),
        Outlet("Outlet"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, AssortmentListType> CONSTANTS = new HashMap<>(3);

        static {
            for (AssortmentListType assortmentListType : values()) {
                CONSTANTS.put(assortmentListType.value, assortmentListType);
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

    public enum AssortmentListTypeTarget {

        ClothingAndHome("ClothingAndHome"),
        Foods("Foods"),
        Outlet("Outlet");

        private String value;

        private static final Map<String, AssortmentListTypeTarget> CONSTANTS = new HashMap<>(3);

        static {
            for (AssortmentListTypeTarget assortmentListType : values()) {
                CONSTANTS.put(assortmentListType.value, assortmentListType);
            }
        }

        AssortmentListTypeTarget(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static AssortmentListTypeTarget fromValue(final String value) {
            final AssortmentListTypeTarget constant = CONSTANTS.get(value);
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
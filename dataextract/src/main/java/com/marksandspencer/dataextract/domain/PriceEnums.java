package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public class PriceEnums {
    public static final String NOT_DEFINED = "NotDefined";

    public enum Group {
        RETAIL("retail"),
        WHOLESALE("wholesale"),
        MINIMUM_SELLING_PRICE("minPrice"),
        COSTPRICE("costPrice");

        private String value;

        private static final Map<String, Group> CONSTANTS = new HashMap<>(3);

        static {
            for (Group t : values()) {
                CONSTANTS.put(t.value, t);
            }
        }

        Group(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static Group fromValue(final String value) {
            final Group constant = CONSTANTS.get(value);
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

    public enum PriceType {
        BASE_PRICE("vkp0PriceInfoList"),         // Corresponds to VKP0 price
        PROMOTIONAL_PRICE("vka0PriceInfoList"),  // Corresponds to VKA0 price
        MERGED_PRICE("mergedPriceInfoList"),       // Corresponds to merged price
        DEFINED_PRICE("");      // Corresponds to validity date sorted VKP0 + VKA0

        private String fieldName;

        PriceType(final String fieldName) {
            this.fieldName = fieldName;
        }

        public String fieldName() {
            return fieldName;
        }
    }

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

}
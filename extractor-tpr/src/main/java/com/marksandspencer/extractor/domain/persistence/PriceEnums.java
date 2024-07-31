package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public class PriceEnums {
    public static final String NOT_DEFINED = "NotDefined";

    public enum Level {

        ORGANISATION("Organisation"),
        PRICELIST("PriceList"),
        STORE("Store"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, Level> CONSTANTS = new HashMap<String, Level>();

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

        private static final Map<String, ConditionType> CONSTANTS = new HashMap<String, ConditionType>();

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

        private static final Map<String, ConditionTypeSap> CONSTANTS = new HashMap<String, ConditionTypeSap>();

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

    public enum ConditionTypeSapJson {

        TPR("VKA0"),
        Retail("VKP0"),
        MinPrice("ZMSP"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);


        private String value;

        private static final Map<String, ConditionTypeSapJson> CONSTANTS = new HashMap<String, ConditionTypeSapJson>();

        static {
            for (ConditionTypeSapJson conditionTypeSapJson : values()) {
                CONSTANTS.put(conditionTypeSapJson.value, conditionTypeSapJson);
            }
        }

        ConditionTypeSapJson(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static ConditionTypeSapJson fromValue(final String value) {
            final ConditionTypeSapJson constant = CONSTANTS.get(value);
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
        UNKNOWN("UNKNOWN");


        private String value;

        private static final Map<String, UnitOfPrice> CONSTANTS = new HashMap<String, UnitOfPrice>();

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

    public enum UnitTypeCode {

        CW("CW"),
        SL("SL"),
        LI("LI"),
        LW("LW"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, UnitTypeCode> CONSTANTS = new HashMap<>();

        static {
            for (UnitTypeCode unitTypeCode : values()) {
                CONSTANTS.put(unitTypeCode.value, unitTypeCode);
            }
        }

        UnitTypeCode(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static UnitTypeCode fromValue(final String value) {
            final UnitTypeCode constant = CONSTANTS.get(value);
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

    public enum Catchweight {

        CATCHWEIGHT("Catchweight"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);


        private String value;

        private static final Map<String, Catchweight> CONSTANTS = new HashMap<String, Catchweight>();

        static {
            for (Catchweight catchweight : values()) {
                CONSTANTS.put(catchweight.value, catchweight);
            }
        }

        Catchweight(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static Catchweight fromValue(final String value) {
            final Catchweight constant = CONSTANTS.get(value);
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

    public enum CatchweightFromSap {

        CW("CW"),
        LI("LI"),
        LW("LW"),
        SL("SL"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, CatchweightFromSap> CONSTANTS = new HashMap<String, CatchweightFromSap>();

        static {
            for (CatchweightFromSap catchweightFromSap : values()) {
                CONSTANTS.put(catchweightFromSap.value, catchweightFromSap);
            }
        }

        CatchweightFromSap(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static CatchweightFromSap fromValue(final String value) {
            final CatchweightFromSap constant = CONSTANTS.get(value);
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

    public enum AssortListType {

        TYPE_A("A"),
        TYPE_B("B"),
        TYPE_C("C"),
        NOT_DEFINED(PriceEnums.NOT_DEFINED);

        private String value;

        private static final Map<String, AssortListType> CONSTANTS = new HashMap<>();

        static {
            for (AssortListType assortlisttype : values()) {
                CONSTANTS.put(assortlisttype.value, assortlisttype);
            }
        }

        AssortListType(final String value) {
            this.value = value;
        }

        @JsonCreator
        public static AssortListType fromValue(final String value) {
            final AssortListType constant = CONSTANTS.get(value);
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
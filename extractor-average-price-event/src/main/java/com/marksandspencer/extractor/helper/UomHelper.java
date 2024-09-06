package com.marksandspencer.extractor.helper;

import com.marksandspencer.extractor.domain.BuomValues;
import com.marksandspencer.utils.middleware.domain.BuomValuesCache;

import java.util.List;

public class UomHelper {

    private UomHelper() {}

    public static BuomValues getUomNumandDenValues(List<BuomValuesCache> buomList, String productId) {
        BuomValues buomValue = new BuomValues();
        for (BuomValuesCache buomValues : buomList) {
            if (productId.equals(buomValues.getId())) {
                buomValue.setbUomNumerator(buomValues.getValue());
                buomValue.setbUomDenomenator(buomValues.getValue2());
            }
        }

        return buomValue;
    }

    public static String getUomBaseValue(List<BuomValuesCache> buomList, String productId) {
        String buom = null;
        for (BuomValuesCache buomValues : buomList) {
            if (productId.equals(buomValues.getId())) {
                buom = buomValues.getValue3();
            }
        }
        return buom;
    }
}

package com.marksandspencer.extractor.factory;


import com.marksandspencer.utils.middleware.domain.BuomValuesCache;

import java.util.ArrayList;
import java.util.List;


public class CacheFactory {

    public static List<BuomValuesCache> createBuomValuesCache() {

        List<BuomValuesCache> buomList = new ArrayList<>();

        BuomValuesCache bumValuesCache = new BuomValuesCache();
        bumValuesCache.setId("000000000000000001");
        bumValuesCache.setValue("1");
        bumValuesCache.setValue2("1");
        bumValuesCache.setValue3("KGM");

        BuomValuesCache bumValuesCache1 = new BuomValuesCache();
        bumValuesCache1.setId("000000000000000002");
        bumValuesCache1.setValue("2");
        bumValuesCache1.setValue2("2");
        bumValuesCache1.setValue3("EA");

        BuomValuesCache bumValuesCache2 = new BuomValuesCache();
        bumValuesCache2.setId("000000000000000003");
        bumValuesCache2.setValue("3");
        bumValuesCache2.setValue2("3");
        bumValuesCache2.setValue3("LTR");

        BuomValuesCache bumValuesCache3 = new BuomValuesCache();
        bumValuesCache3.setId("000000000000000004");
        bumValuesCache3.setValue("3");
        bumValuesCache3.setValue2("3");
        bumValuesCache3.setValue3("EA");

        BuomValuesCache bumValuesCache4 = new BuomValuesCache();
        bumValuesCache4.setId("000000000000000005");
        bumValuesCache4.setValue("4");
        bumValuesCache4.setValue2("4");
        bumValuesCache4.setValue3(null);

        buomList.add(bumValuesCache);
        buomList.add(bumValuesCache1);
        buomList.add(bumValuesCache2);
        buomList.add(bumValuesCache3);
        buomList.add(bumValuesCache4);

        return buomList;
    }
}

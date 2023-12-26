package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.CacheFactory;
import com.marksandspencer.extractor.helper.UomHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UomHelperTest {

    @Test
    public void shouldGetBUomValue() {
        String baseUom = UomHelper.getUomBaseValue(CacheFactory.createBuomValuesCache(), "000000000000000001");
        Assertions.assertEquals("KGM", baseUom);
    }

}

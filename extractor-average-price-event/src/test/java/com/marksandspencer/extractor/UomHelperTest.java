package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.CacheFactory;
import com.marksandspencer.extractor.helper.UomHelper;
import org.junit.Assert;
import org.junit.Test;

public class UomHelperTest {

    @Test
    public void shouldGetBUomValue() {
        String baseUom = UomHelper.getUomBaseValue(CacheFactory.createBuomValuesCache(), "000000000000000001");
        Assert.assertEquals(baseUom, "KGM");
    }

}

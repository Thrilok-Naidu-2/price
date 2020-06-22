package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.CacheFactory;
import com.marksandspencer.extractor.helper.UomHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Uom Helper Test")
public class UomHelperTest {

    @Test
    @DisplayName("Should Get B Uom Value")
    public void shouldGetBUomValue() {
        String baseUom = UomHelper.getUomBaseValue(CacheFactory.createBuomValuesCache(), "000000000000000001");
        Assertions.assertEquals(baseUom, "KGM");
    }
}

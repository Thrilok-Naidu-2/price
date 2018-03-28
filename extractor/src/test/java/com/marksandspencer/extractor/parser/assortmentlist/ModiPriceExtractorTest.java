package com.marksandspencer.extractor.parser.assortmentlist;

import com.marksandspencer.extractor.parser.PriceExtractorTest;

public class ModiPriceExtractorTest extends PriceExtractorTest {

    private static final String MESSAGE_TYPE = "MODI";

    @Override
    public String getMessageType() {
        return MESSAGE_TYPE;
    }

}

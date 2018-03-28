package com.marksandspencer.extractor.parser.assortmentlist;

import com.marksandspencer.extractor.parser.PriceExtractorTest;

public class InitPriceExtractorTest extends PriceExtractorTest {

    private static final String MESSAGE_TYPE = "INIT";

    @Override
    public String getMessageType() {
        return MESSAGE_TYPE;
    }

}

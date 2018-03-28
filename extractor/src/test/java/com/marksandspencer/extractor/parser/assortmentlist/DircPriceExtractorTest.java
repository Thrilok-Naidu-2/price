package com.marksandspencer.extractor.parser.assortmentlist;

import com.marksandspencer.extractor.parser.PriceExtractorTest;

public class DircPriceExtractorTest extends PriceExtractorTest {

    private static final String MESSAGE_TYPE = "DIRC";

    @Override
    public String getMessageType() {
        return MESSAGE_TYPE;
    }

}

package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;

import java.util.ArrayList;

public class OutOfSequenceOffsetFactory {

    private static final String OUT_OF_SEQ_TOPIC = "I0020";

    private static final String OUT_OF_SEQ_OFFSET = "0";

    private static String DESCRIPTION = "Retail";

    public static OutOfSequenceOffset buildOutOfSequenceOffset() {

        OutOfSequenceOffset outOfSequenceOffset =  new OutOfSequenceOffset();
        ArrayList<String> offsetList = new ArrayList<>();
        offsetList.add(OUT_OF_SEQ_OFFSET);
        outOfSequenceOffset.setOffset(offsetList);
        outOfSequenceOffset.setTopic(OUT_OF_SEQ_TOPIC);
        return outOfSequenceOffset;
    }

}

package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;

import java.util.ArrayList;

public class OutOfSequenceOffsetFactory {

    public static final String OUT_OF_SEQ_TOPIC = "I0020";

    private static final int OUT_OF_SEQ_OFFSETS = 100;

    private static String DESCRIPTION = "Retail";

    public static OutOfSequenceOffset buildOutOfSequenceOffset() {

        OutOfSequenceOffset outOfSequenceOffset =  new OutOfSequenceOffset();
        ArrayList<String> offsetList = new ArrayList<>();
        // Offsets of messages from tests in this class persist across tests,
        // so need to be able to process all those messages as out of sequence.
        for (int i = 0; i < OUT_OF_SEQ_OFFSETS; i++) {
            offsetList.add(i + "");
        }
        outOfSequenceOffset.setOffset(offsetList);
        outOfSequenceOffset.setTopic(OUT_OF_SEQ_TOPIC);
        return outOfSequenceOffset;
    }

}

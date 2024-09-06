package com.marksandspencer.helper.price;

import com.marksandspencer.extractor.domain.kafka.I0882Message;


/*
 * Utility File to hold all common business methods
 */
public class ParserUtils {

    private ParserUtils() {}

    private static boolean mdHeaderNotEmpty(final I0882Message message) {
        return message.getPayload() != null
                && message.getPayload().getFranchiseDataSet() != null
                && message.getPayload().getFranchiseDataSet().getIdoc() != null
                && message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader() != null;
    }


    public static I0882Message.MdHeader getMdHeaderFromI0882Message(final I0882Message message) {
        if (mdHeaderNotEmpty(message)) {
            return message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader();
        } else {
            return null;
        }
    }


    public static String getMessageIDocNumber(final I0882Message message) {

        if (message.getPayload() != null
                && message.getPayload().getFranchiseDataSet() != null
                && message.getPayload().getFranchiseDataSet().getIdoc() != null
                && message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata() != null
                && message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum() != null) {
            return message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum();
        }
        return null;
    }

}

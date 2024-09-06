package com.marksandspencer.helper.price;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ParserUtilsTest {

    public I0882Message message;

    @BeforeEach
    public void getMessage() {
        message = I0882MessageCreator.createBareMinimumI0882MessageForI0020();
    }

    @Test
    public void testGetMdHeaderFromI0882MessageNotNull() {
        assertNotNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    public void testGetMdHeaderFromI0882MessageIsNullForMdHeaderNull() {
        message.getPayload().getFranchiseDataSet().getIdoc().setMdHeader(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    public void testGetMdHeaderFromI0882MessageIsNullForIDocNull() {
        message.getPayload().getFranchiseDataSet().setIdoc(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    public void testGetMdHeaderFromI0882MessageIsNullForFranchiseDataSetNull() {
        message.getPayload().setFranchiseDataSet(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    public void testGetMdHeaderFromI0882MessageIsNullForPayloadNull() {
        message.setPayload(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    public void testGetMessageIdocNumber() {
        assertEquals("0000001261206889", ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    public void testGetMessageIdocNumberForPayloadNull() {
        message.setPayload(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    public void testGetMessageIdocNumberForFranchiseDataSetNull() {
        message.getPayload().setFranchiseDataSet(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    public void testGetMessageIdocNumberFoIdocNull() {
        message.getPayload().getFranchiseDataSet().setIdoc(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    public void testGetMessageIdocNumberForIdocMetadataNull() {
        message.getPayload().getFranchiseDataSet().getIdoc().setiDocMetadata(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    public void testGetMessageIdocNumberForIdocNumNull() {
        message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().setDocNum(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

}

package com.marksandspencer.helper.price;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("Parser Utils Test")
public class ParserUtilsTest {

    public I0882Message message;

    @BeforeEach
    public void getMessage() {
        message = I0882MessageCreator.createBareMinimumI0882MessageForI0020();
    }

    @Test
    @DisplayName("Test Get Md Header From I 0882 Message Not Null")
    public void testGetMdHeaderFromI0882MessageNotNull() {
        assertNotNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    @DisplayName("Test Get Md Header From I 0882 Message Is Null For Md Header Null")
    public void testGetMdHeaderFromI0882MessageIsNullForMdHeaderNull() {
        message.getPayload().getFranchiseDataSet().getIdoc().setMdHeader(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    @DisplayName("Test Get Md Header From I 0882 Message Is Null For I Doc Null")
    public void testGetMdHeaderFromI0882MessageIsNullForIDocNull() {
        message.getPayload().getFranchiseDataSet().setIdoc(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    @DisplayName("Test Get Md Header From I 0882 Message Is Null For Franchise Data Set Null")
    public void testGetMdHeaderFromI0882MessageIsNullForFranchiseDataSetNull() {
        message.getPayload().setFranchiseDataSet(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    @DisplayName("Test Get Md Header From I 0882 Message Is Null For Payload Null")
    public void testGetMdHeaderFromI0882MessageIsNullForPayloadNull() {
        message.setPayload(null);
        assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
    }

    @Test
    @DisplayName("Test Get Message Idoc Number")
    public void testGetMessageIdocNumber() {
        assertEquals(ParserUtils.getMessageIDocNumber(message), "0000001261206889");
    }

    @Test
    @DisplayName("Test Get Message Idoc Number For Payload Null")
    public void testGetMessageIdocNumberForPayloadNull() {
        message.setPayload(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    @DisplayName("Test Get Message Idoc Number For Franchise Data Set Null")
    public void testGetMessageIdocNumberForFranchiseDataSetNull() {
        message.getPayload().setFranchiseDataSet(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    @DisplayName("Test Get Message Idoc Number Fo Idoc Null")
    public void testGetMessageIdocNumberFoIdocNull() {
        message.getPayload().getFranchiseDataSet().setIdoc(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    @DisplayName("Test Get Message Idoc Number For Idoc Metadata Null")
    public void testGetMessageIdocNumberForIdocMetadataNull() {
        message.getPayload().getFranchiseDataSet().getIdoc().setiDocMetadata(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }

    @Test
    @DisplayName("Test Get Message Idoc Number For Idoc Num Null")
    public void testGetMessageIdocNumberForIdocNumNull() {
        message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().setDocNum(null);
        assertNull(ParserUtils.getMessageIDocNumber(message));
    }
}

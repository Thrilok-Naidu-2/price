package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.extractor.processor.PriceDataIntegrityProcessor;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class I0882ParserTest {

    private final DataIntegrityProcessor priceDataIntegrityProcessor = mock(PriceDataIntegrityProcessor.class);

    private final CommonUtils commonUtils = mock(CommonUtils.class);

    private final I0882Parser i0882Parser = new I0882Parser(commonUtils, priceDataIntegrityProcessor);

    final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsListForI0020();

    public static I0882Message message;

    public static I0882Message messageWithoutMdInterface;

    public static I0882Message messageWithoutMdHeader;

    public static I0882Message messageWithInvalidDateRange;

    public static I0882Message messageWithDateRangeExceedsMaximum;


    @BeforeAll
    public static void getMessage() {
        message = I0882MessageCreator.createBareMinimumI0882MessageForI0020();
        messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
        messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();
        messageWithInvalidDateRange = I0882MessageCreator.createI0882MessageWithInvalidDateRange();
        messageWithDateRangeExceedsMaximum = I0882MessageCreator.createI0882MessageWithDateRangeExceedsMaximum();
    }

    @Test
    public void testParseMessageToDataIntegrityResult() throws Exception {
        ReflectionTestUtils.setField(i0882Parser, "shouldProcessXmlMessages", true);
        when(priceDataIntegrityProcessor.getDataIntegrityResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(message);
        assertEquals(1, actualResults.size());
        assertEquals("WBBDLD05_0000001261206889", actualResults.get(0).getSourceTransactionId());
    }

    @Test
    public void testJsonParseMessageToDataIntegrityResult() throws Exception {
        ReflectionTestUtils.setField(i0882Parser, "shouldProcessXmlMessages", false);
        when(priceDataIntegrityProcessor.getDataIntegrityJsonResult(
                any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
        )).thenReturn(defaultDataIntegrityResultsList.get(0));
        final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(message);
        assertEquals(1, actualResults.size());
        assertEquals("WBBDLD05_0000001261206889", actualResults.get(0).getSourceTransactionId());
    }


    @Test
    public void testParseMessageToDataIntegrityResultWithoutMdHeader() throws Exception {

        Exception ex = Assertions.assertThrows(Exception.class, () -> {
            when(priceDataIntegrityProcessor.getDataIntegrityResult(
                    any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
            )).thenReturn(defaultDataIntegrityResultsList.get(0));
            final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader);
            assertNull(actualResults);
        });
        Assertions.assertTrue(ex.getMessage().contains(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY));
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithoutMdInterface() throws Exception {

        Exception ex = Assertions.assertThrows(Exception.class, () -> {
            when(priceDataIntegrityProcessor.getDataIntegrityResult(
                    any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
            )).thenReturn(defaultDataIntegrityResultsList.get(0));
            final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface);
            assertNull(actualResults);
        });
        Assertions.assertTrue(ex.getMessage().contains(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY));
    }


    @Test
    public void testParseMessageToDataIntegrityResultWithInvalidDateRange() throws Exception {

        Exception ex = Assertions.assertThrows(Exception.class, () -> {
            when(priceDataIntegrityProcessor.getDataIntegrityResult(
                    any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
            )).thenReturn(defaultDataIntegrityResultsList.get(0));
            final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithInvalidDateRange);
            assertNull(actualResults);
        });
        Assertions.assertTrue(ex.getMessage().contains(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID));
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithDateRangeExceedsMaximum() throws Exception {

        Exception ex = Assertions.assertThrows(Exception.class, () -> {
            when(priceDataIntegrityProcessor.getDataIntegrityResult(
                    any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
            )).thenReturn(defaultDataIntegrityResultsList.get(0));
            final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithDateRangeExceedsMaximum);
            assertNull(actualResults);
        });
        Assertions.assertTrue(ex.getMessage().contains(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID));
    }

    @Test
    public void testParseMessageToDataIntegrityResultWithInvalidFranchiseName() throws Exception {

        Exception ex = Assertions.assertThrows(Exception.class, () -> {
            when(priceDataIntegrityProcessor.getDataIntegrityResult(
                    any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
            )).thenReturn(defaultDataIntegrityResultsList.get(0));
            I0882Message i0882Message = message;
            i0882Message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader().setFranchiseName("NOT_ES");
            final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(i0882Message);
            assertNull(actualResults);
        });
        Assertions.assertTrue(ex.getMessage().contains(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID));
    }
}
package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.exception.PriceExtractorException;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.parser.I0882Parser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Component
public class DataIntegrityHandlerTest {


    private final DataIntegrityRepository dataIntegrityRepository = mock(DataIntegrityRepository.class);

    private final I0882Parser i0882Parser = mock(I0882Parser.class);

    private final DataIntegrityHandler dataIntegrityHandler = new DataIntegrityHandler(dataIntegrityRepository, i0882Parser);

    final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsListForI0020();

    public static I0882Message message;

    public static I0882Message messageWithoutMdInterface;

    public static I0882Message messageWithoutMdHeader;

    @BeforeAll
    public static void getMessage() {
        message = I0882MessageCreator.createBareMinimumI0882MessageForI0020();
        messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
        messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();
    }

    @Test
    public void testProcessMessage() throws PriceExtractorException {
        when(i0882Parser.parseMessageToDataIntegrityResult(message)).thenReturn(defaultDataIntegrityResultsList);
        dataIntegrityHandler.processMessage(message);
        verify(dataIntegrityRepository, times(1)).save(defaultDataIntegrityResultsList.get(0));
        verify(dataIntegrityRepository, times(1)).save(defaultDataIntegrityResultsList.get(1));
    }

    @Test
    public void testProcessMessageWithoutMdInterface() throws PriceExtractorException {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface)).thenThrow(new PriceExtractorException("MdInterface is missing"));
        dataIntegrityHandler.processMessage(messageWithoutMdInterface);
        verify(dataIntegrityRepository, times(0)).save(defaultDataIntegrityResultsList.get(0));
    }

    @Test
    public void testProcessMessageWithoutMdHeader() throws PriceExtractorException {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader)).thenThrow(new PriceExtractorException("MdHeader is missing"));
        dataIntegrityHandler.processMessage(messageWithoutMdHeader);
        verify(dataIntegrityRepository, times(0)).save(defaultDataIntegrityResultsList.get(0));
    }

    @Test
    public void testGetDataIntegrityResultsFromMessage() throws PriceExtractorException {
        when(i0882Parser.parseMessageToDataIntegrityResult(message)).thenReturn(defaultDataIntegrityResultsList);
        final List<DataIntegrityResult> actualResults = dataIntegrityHandler.getDataIntegrityResultsFromMessage(message);
        assertEquals(defaultDataIntegrityResultsList.get(0).getSourceTransactionId(), actualResults.get(0).getSourceTransactionId());
    }

    @Test
    public void testGetDataIntegrityResultsFromMessageWithoutMdInterface() throws PriceExtractorException {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface)).thenThrow(new PriceExtractorException("MdInterface is missing"));
        final List<DataIntegrityResult> actualResults = dataIntegrityHandler.getDataIntegrityResultsFromMessage(messageWithoutMdInterface);
        assertEquals(0, actualResults.size());
    }

    @Test
    public void testGetDataIntegrityResultsFromMessageWithoutMdHeader() throws PriceExtractorException {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader)).thenThrow(new PriceExtractorException("MdHeader is missing"));
        final List<DataIntegrityResult> actualResults = dataIntegrityHandler.getDataIntegrityResultsFromMessage(messageWithoutMdHeader);
        assertEquals(0, actualResults.size());
    }
}


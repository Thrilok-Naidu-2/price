package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.parser.I0882Parser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Component
@DisplayName("Data Integrity Handler Test")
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
    @DisplayName("Test Process Message")
    public void testProcessMessage() throws Exception {
        when(i0882Parser.parseMessageToDataIntegrityResult(message)).thenReturn(defaultDataIntegrityResultsList);
        dataIntegrityHandler.processMessage(message);
        verify(dataIntegrityRepository, times(1)).save(defaultDataIntegrityResultsList.get(0));
        verify(dataIntegrityRepository, times(1)).save(defaultDataIntegrityResultsList.get(1));
    }

    @Test
    @DisplayName("Test Process Message Without Md Interface")
    public void testProcessMessageWithoutMdInterface() throws Exception {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface)).thenThrow(new Exception("MdInterface is missing"));
        dataIntegrityHandler.processMessage(messageWithoutMdInterface);
        verify(dataIntegrityRepository, times(0)).save(defaultDataIntegrityResultsList.get(0));
    }

    @Test
    @DisplayName("Test Process Message Without Md Header")
    public void testProcessMessageWithoutMdHeader() throws Exception {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader)).thenThrow(new Exception("MdHeader is missing"));
        dataIntegrityHandler.processMessage(messageWithoutMdHeader);
        verify(dataIntegrityRepository, times(0)).save(defaultDataIntegrityResultsList.get(0));
    }

    @Test
    @DisplayName("Test Get Data Integrity Results From Message")
    public void testGetDataIntegrityResultsFromMessage() throws Exception {
        when(i0882Parser.parseMessageToDataIntegrityResult(message)).thenReturn(defaultDataIntegrityResultsList);
        final List<DataIntegrityResult> actualResults = dataIntegrityHandler.getDataIntegrityResultsFromMessage(message);
        assertEquals(defaultDataIntegrityResultsList.get(0).getSourceTransactionId(), actualResults.get(0).getSourceTransactionId());
    }

    @Test
    @DisplayName("Test Get Data Integrity Results From Message Without Md Interface")
    public void testGetDataIntegrityResultsFromMessageWithoutMdInterface() throws Exception {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface)).thenThrow(new Exception("MdInterface is missing"));
        final List<DataIntegrityResult> actualResults = dataIntegrityHandler.getDataIntegrityResultsFromMessage(messageWithoutMdInterface);
        assertEquals(0, actualResults.size());
    }

    @Test
    @DisplayName("Test Get Data Integrity Results From Message Without Md Header")
    public void testGetDataIntegrityResultsFromMessageWithoutMdHeader() throws Exception {
        when(i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader)).thenThrow(new Exception("MdHeader is missing"));
        final List<DataIntegrityResult> actualResults = dataIntegrityHandler.getDataIntegrityResultsFromMessage(messageWithoutMdHeader);
        assertEquals(0, actualResults.size());
    }
}

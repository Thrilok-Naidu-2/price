package com.marksandspencer.extractor.handler;


import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.extractor.domain.kafka.A11Report;
import com.marksandspencer.extractor.exception.TprPriceHandlerException;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.processor.TprDeletionProcessor;
import com.marksandspencer.extractor.utils.A11ReportMessageCreator;
import com.marksandspencer.extractor.utils.ReportResponseGenerator;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;


@ExtendWith(MockitoExtension.class)
public class KafkaMessageHandlerTest {

    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/targets/A11Report-schema.json");

    @InjectMocks
    private KafkaMessageHandler kafkaMessageHandler;

    @Mock
    private KafkaMessageParser kafkaMessageParser;

    @Mock
    private TprDeletionProcessor tprDeletionProcessor;


    public static ConsumerRecord<String, String> consumerRecord;

    @BeforeAll
    public static void createConsumerRecord() throws IOException {
        consumerRecord = new ConsumerRecord<String, String>("test_topic",
                0, 0L, "mykey", A11ReportMessageCreator.createBareMinimumA11ReportMsgJson());

    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process is working as expected")
    public void testProcess() throws IOException, ProcessingException {
        final A11Report a11ReportMsg = A11ReportMessageCreator.createBareMinimumA11ReportMsg();
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenReturn(a11ReportMsg);

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(tprDeletionProcessor, times(1)).deleteTprForStoreLevelPrice(a11ReportMsg);

        final ProcessingReport result = validationJsonUtils.getJsonValidationReport(a11ReportMsg);

        assertTrue(result.isSuccess(), ReportResponseGenerator.getReportResponse(result));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process catches Kafka exception")
    public void testProcessForKafkaException() throws IOException {
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenThrow(new TprPriceHandlerException("Message unsuccessfully read from Kafka due to invalid JSON."));
        kafkaMessageHandler.process(consumerRecord);
        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(tprDeletionProcessor, times(0)).deleteTprForStoreLevelPrice(any(A11Report.class));
    }

}

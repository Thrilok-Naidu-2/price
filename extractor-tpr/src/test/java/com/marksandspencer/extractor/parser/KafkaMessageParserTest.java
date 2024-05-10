package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.A11Report;
import com.marksandspencer.extractor.exception.TprPriceHandlerException;
import com.marksandspencer.extractor.utils.A11ReportMessageCreator;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;


import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class KafkaMessageParserTest {

    @Mock
    ObjectMapper objectMapper;

    @InjectMocks
    private KafkaMessageParser kafkaMessageParser;

    @Test
    @DisplayName("Test case to verify kafkaMessageParser is correct and mapping is fine")
    public void testUnmarshallWithValidFields() throws Exception {
        String json = A11ReportMessageCreator.createBareMinimumA11ReportMsgJson();
        A11Report a11ReportMsg = A11ReportMessageCreator.createBareMinimumA11ReportMsg();
        when(objectMapper.readValue(json, A11Report.class)).thenReturn(a11ReportMsg);

        A11Report expectedPurchaseOrderMsg = kafkaMessageParser.unmarshal(new ConsumerRecord<String, String>("test_topic",
                0, 0L, "mykey", json));

        verify(objectMapper, times(1)).readValue(json, A11Report.class);

        assertAll("Testing A11Report message is same as expected",
                () -> assertTrue(EqualsBuilder.reflectionEquals(a11ReportMsg, expectedPurchaseOrderMsg)),
                () -> assertEquals("0", MDC.get("offset")));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageParser throws Exception for invalid JSON")
    public void testUnmarshallWithInvalidJson() throws Exception {
        String json = A11ReportMessageCreator.createBareMinimumA11ReportMsgJson();
        when(objectMapper.readValue(json, A11Report.class)).thenThrow(new TprPriceHandlerException("Invalid JSON"));
        assertThrows(TprPriceHandlerException.class, getExecutable(json));
        verify(objectMapper, times(1)).readValue(json, A11Report.class);
    }

    @NotNull
    private Executable getExecutable(String json) {
        return new Executable() {
            @Override
            public void execute() throws Throwable {
                kafkaMessageParser.unmarshal(new ConsumerRecord<String, String>("test_topic",
                        0, 0L, "mykey", json));
            }
        };
    }


}

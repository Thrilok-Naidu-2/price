package com.marksandspencer.price.kafka;

import com.marksandspencer.price.domain.event.AdminPriceLabelUpdateEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Kafka Message Sender Test")
public class KafkaMessageSenderTest {

    @Mock
    private KafkaProducer kafkaProducer;

    @InjectMocks
    private KafkaMessageSender kafkaMessageSender;

    private static final String RETRIES = "retries";

    private static final String RETRIES_NO = "2";

    private static final String WAITTIME = "waitTime";

    private static final String WAIT_TIME = "20000";

    private static final String TOPIC = "topic";

    private static final String TOPIC_VALUE = "AdminLabelTypeUpdate";

    @BeforeEach
    public void setup() {
        ReflectionTestUtils.setField(kafkaMessageSender, TOPIC, TOPIC_VALUE);
        ReflectionTestUtils.setField(kafkaMessageSender, RETRIES, RETRIES_NO);
        ReflectionTestUtils.setField(kafkaMessageSender, WAITTIME, WAIT_TIME);
    }

    @Test
    @DisplayName("Should Throw Exception After Max Retries Kafka Async")
    public void shouldThrowExceptionAfterMaxRetriesKafkaAsync() throws Exception {
        assertThrows(NullPointerException.class, () -> {
            when(kafkaProducer.send(any(ProducerRecord.class))).thenReturn(null);
            kafkaMessageSender.sendMessage(new AdminPriceLabelUpdateEvent());
        });
    }

    @Test
    @DisplayName("Should Retry Kafka Async")
    public void shouldRetryKafkaAsync() {
        when(kafkaProducer.send(any(ProducerRecord.class))).thenReturn(null);
        try {
            kafkaMessageSender.sendMessage(new AdminPriceLabelUpdateEvent());
        } catch (Exception e) {
            e.printStackTrace();
        }
        verify(kafkaProducer, times(4)).send(any(ProducerRecord.class));
    }
}

package com.marksandspencer.price.kafka;

import com.marksandspencer.price.domain.event.AdminPriceLabelUpdateEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;


import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;

@RunWith(MockitoJUnitRunner.class)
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

	@Before
	public void setup() {
		ReflectionTestUtils.setField(kafkaMessageSender, TOPIC, TOPIC_VALUE);
		ReflectionTestUtils.setField(kafkaMessageSender, RETRIES, RETRIES_NO);
		ReflectionTestUtils.setField(kafkaMessageSender, WAITTIME, WAIT_TIME);
	}

	@Test(expected = NullPointerException.class)
	public void shouldThrowExceptionAfterMaxRetriesKafkaAsync() throws Exception {
		when(kafkaProducer.send(any(ProducerRecord.class))).thenReturn(null);
		kafkaMessageSender.sendMessage(new AdminPriceLabelUpdateEvent());
	}

	@Test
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

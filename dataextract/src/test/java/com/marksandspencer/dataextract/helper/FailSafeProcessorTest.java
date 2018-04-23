package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.FailSafeConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.doThrow;

@RunWith(MockitoJUnitRunner.class)
public class FailSafeProcessorTest {

	@Mock
	private FailSafeConfig failSafeConfig;

	@Mock
	private FailSafeTask failSafeTask;

	@InjectMocks
	private FailSafeProcessor failSafeProcessor;

	@Test
	public void notProcessedIfMaxAttemptsIsZero() {
		when(failSafeConfig.getMaxAttempts()).thenReturn(0);

		failSafeProcessor.execTaskRetryIfFails(failSafeTask);

		verify(failSafeTask, never()).execute();
		verify(failSafeTask, never()).getWarnMessage();
		verify(failSafeTask, never()).getErrMessage();
		verify(failSafeConfig, never()).getWaitBetweenAttemptsMs();
	}

	@Test
	public void processedOnceIfMaxAttemptsGreaterThenZeroAndNoException() {
		when(failSafeConfig.getMaxAttempts()).thenReturn(3);

		failSafeProcessor.execTaskRetryIfFails(failSafeTask);

		verify(failSafeTask, times(1)).execute();
		verify(failSafeTask, never()).getWarnMessage();
		verify(failSafeTask, never()).getErrMessage();
		verify(failSafeConfig, never()).getWaitBetweenAttemptsMs();
	}

	@Test
	public void recoversWithWarningIfNotAllAttemptsFailed() {
		when(failSafeConfig.getMaxAttempts()).thenReturn(3);
		when(failSafeConfig.getWaitBetweenAttemptsMs()).thenReturn(100);
		Exception exception = new NullPointerException("Test");
		doThrow(exception).doNothing().when(failSafeTask).execute();

		failSafeProcessor.execTaskRetryIfFails(failSafeTask);

		verify(failSafeTask, times(2)).execute();
		verify(failSafeTask, times(1)).getWarnMessage();
		verify(failSafeTask, never()).getErrMessage();
		verify(failSafeConfig, times(1)).getWaitBetweenAttemptsMs();
	}

	@Test
	public void failsWithExceptionIfAllAttemptsFailed() {
		when(failSafeConfig.getMaxAttempts()).thenReturn(3);
		when(failSafeConfig.getWaitBetweenAttemptsMs()).thenReturn(100);
		Exception exception = new NullPointerException("Test");
		doThrow(exception).when(failSafeTask).execute();

		try	{
			failSafeProcessor.execTaskRetryIfFails(failSafeTask);
			fail("Expected to throw exception");
		} catch (Throwable throwable) {
			assertEquals(exception, throwable);
		}

		verify(failSafeTask, times(3)).execute();
		verify(failSafeTask, times(2)).getWarnMessage();
		verify(failSafeTask, times(1)).getErrMessage();
		verify(failSafeConfig, times(2)).getWaitBetweenAttemptsMs();
	}

}
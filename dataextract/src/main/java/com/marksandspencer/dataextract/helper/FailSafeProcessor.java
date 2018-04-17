package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.FailSafeConfig;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class FailSafeProcessor {

	private final Log logger = LogFactory.getLog(getClass());

	private final FailSafeConfig failSafeConfig;

	public FailSafeProcessor(FailSafeConfig failSafeConfig) {
		this.failSafeConfig = failSafeConfig;
	}

	public void execTaskRetryIfFails(FailSafeTask failSafeTask) {
		int maxAttempts = failSafeConfig.getMaxAttempts();

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			try {
				failSafeTask.execute();
				break;
			} catch (Throwable throwable) {
				if (attempt < maxAttempts) {
					logger.warn(failSafeTask.getWarnMessage() + "; Attempt: " + attempt, throwable);
					waitBetweenAttempts();
				} else {
					logger.error(failSafeTask.getErrMessage() + ";  Max attempts reached: " + maxAttempts, throwable);
					throw throwable;
				}
			}
		}
	}

	private void waitBetweenAttempts() {
		try {
			Thread.sleep(failSafeConfig.getWaitBetweenAttemptsMs());
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

}

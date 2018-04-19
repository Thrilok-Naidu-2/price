package com.marksandspencer.dataextract.configuration;

public interface FailSafeConfig {

	int getMaxAttempts();

	int getWaitBetweenAttemptsMs();
}

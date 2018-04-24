package com.marksandspencer.dataextract.configuration;

public interface ProcessingConfig {

	ProcessingType getType();

	int getEstimatedTimeToCreateInSec();

	int getExtractInterval();

}

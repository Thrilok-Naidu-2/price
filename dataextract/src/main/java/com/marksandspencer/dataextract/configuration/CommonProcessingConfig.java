package com.marksandspencer.dataextract.configuration;

import javax.validation.constraints.NotNull;

public abstract class CommonProcessingConfig implements ProcessingConfig {

	@NotNull
	private ProcessingType type;

	/**
	 * The extract interval in hours. Before the expiry of this period an existing extract is retuned to the used while after that a new extract is initiated.
	 */
	@NotNull
	private int extractInterval;

	/**
	 * The estimated time of creation of a new extract. Not an exact value just a best guess. It is set based on previous runs per environment. Depends on the used dataset and the machine/environment specification.
	 */
	@NotNull
	private int estimatedTimeToCreateInSec;

	public CommonProcessingConfig(ProcessingType type) {
		this.type = type;
	}

	@Override
	public ProcessingType getType() {
		return type;
	}

	public void setType(final ProcessingType type) {
		this.type = type;
	}

	@Override
	public int getExtractInterval() {
		return extractInterval;
	}

	public void setExtractInterval(final int extractInterval) {
		this.extractInterval = extractInterval;
	}

	@Override
	public int getEstimatedTimeToCreateInSec() {
		return estimatedTimeToCreateInSec;
	}

	public void setEstimatedTimeToCreateInSec(final int estimatedTimeToCreateInSec) {
		this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
	}

}

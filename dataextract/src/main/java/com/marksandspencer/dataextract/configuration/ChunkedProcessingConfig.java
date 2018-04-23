package com.marksandspencer.dataextract.configuration;

import javax.validation.constraints.NotNull;

/**
 * Configuration parameters that supposed to be set in application.yml and retrieved by configuration classes inherited from this class.
 * The default values are overwritten by the values specified in application.yml.
 */
public abstract class ChunkedProcessingConfig extends CommonProcessingConfig implements FailSafeConfig {

	@NotNull
	private int chunkSize;

	/**
	 * The number of threads used to run the chunk extracts parallel.<br/>
	 * Default: 1<br/>
	 */
	private int queryThreadNo = 1;

	/**
	 * The maximum number of attempts to try to extract a chunk in case of failure.<br/>
	 * Default: 3<br/>
	 */
	private int maxAttempts = 3;

	/**
	 * The waiting time between attempts when a chunk extract failed and retrying.<br/>
	 * Default: 5s<br/>
	 */
	private int waitBetweenAttemptsMs = 5000;

	/**
	 * To delete or not the temporary files. Can be useful not to delete them in case of debugging.<br/>
	 * Default: true<br/>
	 */
	private boolean deleteTempFiles = true;


	public ChunkedProcessingConfig() {
		super(ProcessingType.CHUNKED);
	}

	@Override
	public void setType(final ProcessingType type) {
		if (ProcessingType.CHUNKED != type) {
			throw new IllegalArgumentException("Invalid type for ChunkedProcessingConfig: " + type);
		}
	}

	private TestMode testMode = new TestMode();

	public int getChunkSize() {
		return chunkSize;
	}

	public void setChunkSize(final int chunkSize) {
		this.chunkSize = chunkSize;
	}

	public int getQueryThreadNo() {
		return queryThreadNo;
	}

	public void setQueryThreadNo(final int queryThreadNo) {
		this.queryThreadNo = queryThreadNo;
	}

	@Override
	public int getMaxAttempts() {
		return maxAttempts;
	}

	public void setMaxAttempts(final int maxAttempts) {
		this.maxAttempts = maxAttempts;
	}

	@Override
	public int getWaitBetweenAttemptsMs() {
		return waitBetweenAttemptsMs;
	}

	public void setWaitBetweenAttemptsMs(final int waitBetweenAttemptsMs) {
		this.waitBetweenAttemptsMs = waitBetweenAttemptsMs;
	}

	public boolean isDeleteTempFiles() {
		return deleteTempFiles;
	}

	public void setDeleteTempFiles(final boolean deleteTempFiles) {
		this.deleteTempFiles = deleteTempFiles;
	}

	public TestMode getTestMode() {
		return testMode;
	}

	public void setTestMode(final TestMode testMode) {
		this.testMode = testMode;
	}

	public static class TestMode {

		/**
		 * Is test mode enabled/active or not. All other test mode parameters take effect only if enabled.<br/>
		 * Default: false<br/>
		 */
		private boolean enabled = false;

		/**
		 * The (page)number of the first chunk. 0 based.<br/>
		 * Default: 0<br/>
		 */
		private int firstChunkNo = 0;

		/**
		 * The number of chunks retrieved.<br/>
		 * Default: Integer.MAX_VALUE (= virtually unlimited)<br/>
		 */
		private int maxNumOfChunks = Integer.MAX_VALUE;

		public boolean isEnabled() {
			return enabled;
		}

		public void setEnabled(final boolean enabled) {
			this.enabled = enabled;
		}

		public int getFirstChunkNo() {
			return firstChunkNo;
		}

		public void setFirstChunkNo(final int firstChunkNo) {
			this.firstChunkNo = firstChunkNo;
		}

		public int getMaxNumOfChunks() {
			return maxNumOfChunks;
		}

		public void setMaxNumOfChunks(final int maxNumOfChunks) {
			this.maxNumOfChunks = maxNumOfChunks;
		}
	}

}

package com.marksandspencer.dataextract.exception;

public class ChunkExtractException extends RuntimeException {
	public ChunkExtractException() {
	}

	public ChunkExtractException(final String message) {
		super(message);
	}

	public ChunkExtractException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public ChunkExtractException(final Throwable cause) {
		super(cause);
	}

	public ChunkExtractException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}
}

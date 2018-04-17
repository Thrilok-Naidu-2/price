package com.marksandspencer.dataextract.exception;

public class RuntimeExceptionWrapper extends RuntimeException {
	public RuntimeExceptionWrapper() {
	}

	public RuntimeExceptionWrapper(final String message) {
		super(message);
	}

	public RuntimeExceptionWrapper(final String message, final Throwable cause) {
		super(message, cause);
	}

	public RuntimeExceptionWrapper(final Throwable cause) {
		super(cause);
	}

	public RuntimeExceptionWrapper(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}
}

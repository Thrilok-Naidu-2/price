package com.marksandspencer.dataextract.helper;

public interface FailSafeTask {

	void execute();

	String getWarnMessage();

	String getErrMessage();

}

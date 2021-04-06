package com.marksandspencer.extractor.constants;

public final class DataIntegrityConstants {

	public static final long MAX_NO_OF_DAYS_FOR_IGNORING = 60L;

	public static final String ES_FRANCHISE_NAME = "ES";

	public static final String MSG_MD_HEADER_IS_NULL_OR_EMPTY = "MdHeader is null or empty";

	public static final String MSG_MD_INTERFACE_IS_NULL_OR_EMPTY = "MdInterfaces is null or empty";

	public static final String MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID = "Ignoring message as Date Range exceeds maximum days or is invalid";

	public static final String MSG_AS_FRANCHISE_NAME_INVALID = "Ignoring message as Franchise Name is not ES";

	public static final String INTERFACE_I0016 = "I0016";

	private DataIntegrityConstants() {
	}
}

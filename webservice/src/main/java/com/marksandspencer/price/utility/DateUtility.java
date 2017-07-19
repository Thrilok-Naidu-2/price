package com.marksandspencer.price.utility;

import com.marksandspencer.price.exception.DateFormatException;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtility {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern(""
			+ "[yyyy/MM/dd HH:mm:ss.SSSSSS]"
			+ "[dd/M/yyyy HH:mm:ss.SSSSSS]"
			+ "[yyyy-MM-dd'T'HH:mm:ss'Z']"
			+ "[yyyy-MM-dd'T'HH:mm:ss.SSS[ Z]]"
			+ "[E MMM dd HH:mm:ss z yyyy]");

	public static boolean isDateValidFormat(final String date) {
		boolean valid = true;
		try {
			LocalDateTime.parse(date, formatter);
		} catch (DateTimeException e) {
			valid = false;
		}
		return valid;
	}

	/**
	 * Return true if the price valid from date is after the given date and therefore has prices that are relevant.
	 *
	 * @param firstDate
	 * 		the date from the price object
	 * @param secondDate
	 * 		the date from the user
	 * @return true if price valid from date is after or equals the start date
	 */
	public static boolean dateIsAfterOrEqualsGivenDate(final String firstDate, final String secondDate) {
		final LocalDateTime firstDateFormatted = LocalDateTime.parse(firstDate, formatter);
		final LocalDateTime secondDateFormatted = LocalDateTime.parse(secondDate, formatter);
		return firstDateFormatted.isEqual(secondDateFormatted) || firstDateFormatted.isAfter(secondDateFormatted);
	}

	public static void validateDateRange(final String startDate, final String endDate) {
		if (!CommonUtils.hasEmptyString(startDate, endDate)) {
			validateDate(startDate);
			validateDate(endDate);
			validateDateIsBeforeDate(startDate, endDate);
		}
	}

	private static void validateDate(final String date) {
		if (!CommonUtils.isEmptyString(date) && !DateUtility.isDateValidFormat(date)) {
			throw new DateFormatException("Date " + date + " is in invalid format");
		}
	}

	private static void validateDateIsBeforeDate(final String startDate, final String endDate) {
		if (!DateUtility.dateIsAfterOrEqualsGivenDate(endDate, startDate)) {
			throw new IllegalArgumentException("Start date of " + startDate + " must be after end date of " + endDate);
		}
	}
}

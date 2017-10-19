package com.marksandspencer.price.utility;

import java.time.LocalDate;

public class DateUtility {

	/**
	 * Return true if the price valid from date is after the given date and therefore has prices that are relevant.
	 *
	 * @param firstDate
	 * 		the date from the price object
	 * @param secondDate
	 * 		the date from the user
	 * @return true if price valid from date is after or equals the start date
	 */
	public static boolean dateIsAfterOrEqualsGivenDate(final LocalDate firstDate, final LocalDate secondDate) {
		return firstDate.equals(secondDate) || dateIsAfterGivenDate(firstDate, secondDate);
	}

	public static boolean dateIsAfterGivenDate(final LocalDate firstDate, final LocalDate secondDate) {
		return firstDate.isAfter(secondDate);
	}

	public static void validateDateRange(final LocalDate startDate, final LocalDate endDate) {
		if (!CommonUtils.hasEmptyObjects(startDate, endDate)) {
			validateDateIsBeforeDate(startDate, endDate);
		}
	}

	private static void validateDateIsBeforeDate(final LocalDate startDate, final LocalDate endDate) {
		if (!DateUtility.dateIsAfterOrEqualsGivenDate(endDate, startDate)) {
			throw new IllegalArgumentException("Start date of " + startDate + " must be after end date of " + endDate);
		}
	}

	/**
	 * Historical Range is defined as date is 3 months in the past from today's date.
	 * @param date date passed for check against history
	 * @return true if endDate is within historical range
	 */
	public static boolean validateDateAsHistory(final LocalDate date) {
		return date.isBefore(LocalDate.now().minusMonths(3));
	}
}

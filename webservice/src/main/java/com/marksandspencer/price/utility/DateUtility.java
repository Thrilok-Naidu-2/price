package com.marksandspencer.price.utility;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.exception.ValidationException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.util.Date;

import static org.apache.commons.lang3.StringUtils.isEmpty;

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

//	public static void validateDateRangeForFuturePrices(final LocalDate startDate, final LocalDate endDate) {
//		if (!CommonUtils.hasEmptyObjects(startDate, endDate)) {
//			validateDateIsBeforeDate(startDate, endDate);
//			validateDateRangeisWithinGivenDays(startDate, endDate, 7);
////			validateStartAndEndDatesAreNotPastDates(startDate, endDate);
//		}
//
//
//	}

	private static void validateStartAndEndDatesAreNotPastDates(final LocalDate firstDate, final LocalDate secondDate) {

		LocalDate currentDate = LocalDate.now();
		if (firstDate.compareTo(currentDate) < 0 || secondDate.compareTo(currentDate) < 0) {
			throw new IllegalArgumentException("Dates must be either current or future " + firstDate + "," + secondDate);
		}

	}

//	private static void validateDateRangeisWithinGivenDays(final LocalDate startDate, final LocalDate endDate, int n) {
//		final long daysBetweenDates = ChronoUnit.DAYS.between(startDate, endDate);
//		int daysBetweenDates <= priceConfig.getMaximumDaysForEffectiveFrom();
//		if (diff > n) {
//			System.out.println("failed check");
//			throw new IllegalArgumentException("Date range must be within " + n + " days " + startDate + "," + endDate);
//		}
//	}

	/**
	 * Historical Range is defined as date in months and years pulled from config in the past from today's date.
	 * @param date date passed for check against history range
	 * @param months months history range value
	 * @param years years history range value
	 * @return true if date is within historical range
	 */
	public static boolean validateDateAsHistory(final LocalDate date, String months, String years) {
		return date.isBefore(LocalDate.now().minusYears(Long.parseLong(years)).minusMonths(Long.parseLong(months)));
	}

	public static void validateDateRangeForPriceLevel(final LocalDate startDate, final LocalDate endDate, final PriceEnums.Level level) {
		if (level == PriceEnums.Level.STORE) {
			if (!CommonUtils.hasEmptyObjects(startDate, endDate)) {
				isStartDateEqualToEndDate(startDate, endDate);
			}
		} else if (level == PriceEnums.Level.PRICELIST) {
			validateDateRange(startDate, endDate);
		}
	}

	private static void isStartDateEqualToEndDate(final LocalDate startDate, final LocalDate endDate) {
		if (!startDate.equals(endDate)) {
			throw new IllegalArgumentException("Start date of " + startDate + " should be equal to  end date of " + endDate);
		}
	}

	public static Instant getInstantFromParsedDate(final String sinceUpdatedRegex) throws ValidationException {
		if (!isEmpty(sinceUpdatedRegex)) {
			try {
				TemporalAccessor temporalAccessor = DateTimeFormatter.ISO_DATE.parse(sinceUpdatedRegex);
				LocalDate localDate = LocalDate.from(temporalAccessor);
				return localDate.atStartOfDay().toInstant(ZoneOffset.UTC);
			} catch (DateTimeParseException dateException) {
				try {
					TemporalAccessor temporalAccessor = DateTimeFormatter.ISO_DATE_TIME.parse(sinceUpdatedRegex);
					LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
					return localDateTime.toInstant(ZoneOffset.UTC);
				} catch (DateTimeParseException dateTimeException) {
					throw new ValidationException(sinceUpdatedRegex + " is an unsupported Date/DateTime Format. Only following ISO Formats are supported [yyyy-MM-dd, yyyy-MM-dd'T'HH:mm:ss.SSSZ].");
				}
			}
		} else {
			return null;
		}
	}

	public static Date getUtilDateFromLocalDate(LocalDate localDate) {
		if (null != localDate) {
			return Date.from(localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
		}
		return null;
	}
}

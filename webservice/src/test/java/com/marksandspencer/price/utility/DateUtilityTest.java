package com.marksandspencer.price.utility;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DateUtilityTest {

    @Test
    public void shouldGetTrueDateIsAfter() {
        final LocalDate DATE_EARLY = LocalDate.parse("2017-05-08");
        final LocalDate DATE_LATER = LocalDate.parse("2020-05-08");
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(DATE_LATER, DATE_EARLY));
    }

    @Test
    public void shouldGetTrueDateIsSame() {
        final LocalDate DATE = LocalDate.parse("2017-05-08");
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(DATE, DATE));
    }

    @Test
    public void shouldGetFalseDateIsNotAfter() {
        final LocalDate DATE = LocalDate.parse("2020-05-08");
        final LocalDate DATE_NOT_LATER = LocalDate.parse("2017-05-08");
        assertFalse(DateUtility.dateIsAfterOrEqualsGivenDate(DATE_NOT_LATER, DATE));
    }

    @Test
    public void shouldGetTrueForHistoricalDate() {
        assertTrue(DateUtility.validateDateAsHistory(LocalDate.now().minusMonths(4), "3", "0"));
    }

    @Test
    public void shouldGetFalseForHistoricalDate() {
        assertFalse(DateUtility.validateDateAsHistory(LocalDate.now(), "3", "0"));
    }
}

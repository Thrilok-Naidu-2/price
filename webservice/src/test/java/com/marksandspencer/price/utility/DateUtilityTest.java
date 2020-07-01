package com.marksandspencer.price.utility;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Date Utility Test")
public class DateUtilityTest {

    @Test
    @DisplayName("Should Get True Date Is After")
    public void shouldGetTrueDateIsAfter() {
        final LocalDate DATE_EARLY = LocalDate.parse("2017-05-08");
        final LocalDate DATE_LATER = LocalDate.parse("2020-05-08");
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(DATE_LATER, DATE_EARLY));
    }

    @Test
    @DisplayName("Should Get True Date Is Same")
    public void shouldGetTrueDateIsSame() {
        final LocalDate DATE = LocalDate.parse("2017-05-08");
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(DATE, DATE));
    }

    @Test
    @DisplayName("Should Get False Date Is Not After")
    public void shouldGetFalseDateIsNotAfter() {
        final LocalDate DATE = LocalDate.parse("2020-05-08");
        final LocalDate DATE_NOT_LATER = LocalDate.parse("2017-05-08");
        assertFalse(DateUtility.dateIsAfterOrEqualsGivenDate(DATE_NOT_LATER, DATE));
    }

    @Test
    @DisplayName("Should Get True For Historical Date")
    public void shouldGetTrueForHistoricalDate() {
        assertTrue(DateUtility.validateDateAsHistory(LocalDate.now().minusMonths(4), "3", "0"));
    }

    @Test
    @DisplayName("Should Get False For Historical Date")
    public void shouldGetFalseForHistoricalDate() {
        assertFalse(DateUtility.validateDateAsHistory(LocalDate.now(), "3", "0"));
    }
}

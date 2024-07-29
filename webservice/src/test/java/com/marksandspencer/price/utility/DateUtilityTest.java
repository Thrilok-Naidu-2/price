package com.marksandspencer.price.utility;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DateUtilityTest {

    @Test
    public void shouldGetTrueDateIsAfter() {
        final LocalDate dateEarly = LocalDate.parse("2017-05-08");
        final LocalDate dateLater = LocalDate.parse("2020-05-08");
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(dateLater, dateEarly));
    }

    @Test
    public void shouldGetTrueDateIsSame() {
        final LocalDate date = LocalDate.parse("2017-05-08");
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(date, date));
    }

    @Test
    public void shouldGetFalseDateIsNotAfter() {
        final LocalDate date = LocalDate.parse("2020-05-08");
        final LocalDate dateNotLater = LocalDate.parse("2017-05-08");
        assertFalse(DateUtility.dateIsAfterOrEqualsGivenDate(dateNotLater, date));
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

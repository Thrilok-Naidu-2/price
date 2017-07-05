package com.marksandspencer.price.utility;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DateUtilityTest {

    @Test
    public void shouldGetValidDateFormat_1() {
        final boolean valid = DateUtility.isDateValidFormat("20/03/2017 22:00:00.256145");
        assertTrue(valid);
    }

    @Test
    public void shouldGetValidDateFormat_2() {
        final boolean valid = DateUtility.isDateValidFormat("2016/03/23 22:00:00.256145");
        assertTrue(valid);
    }

    @Test
    public void shouldGetValidDateFormat_3() {
        final boolean valid = DateUtility.isDateValidFormat("2017-05-08T23:00:00Z");
        assertTrue(valid);
    }

    @Test
    public void shouldGetValidDateFormat_4() {
        final boolean valid = DateUtility.isDateValidFormat("2016-03-23T22:00:00.123");
        assertTrue(valid);
    }

    @Test
    public void shouldGetDateFormatIsNotValid() {
        final boolean valid = DateUtility.isDateValidFormat("30-12-1200");
        assertFalse(valid);
    }

    @Test
    public void shouldGetDateFormatIsValid() {
        final boolean valid = DateUtility.isDateValidFormat("Sat Apr 02 01:00:00 BST 2011");
        assertTrue(valid);
    }

    @Test
    public void shouldGetTrueDateIsAfter() {
        final String DATE_EARLY = "2017-05-08T23:00:00Z";
        final String DATE_LATER = "2020-05-08T23:00:00Z";
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(DATE_LATER, DATE_EARLY));
    }

    @Test
    public void shouldGetTrueDateIsSame() {
        final String DATE = "2017-05-08T23:00:00Z";
        assertTrue(DateUtility.dateIsAfterOrEqualsGivenDate(DATE, DATE));
    }

    @Test
    public void shouldGetFalseDateIsNotAfter() {
        final String DATE = "2020-05-08T23:00:00Z";
        final String DATE_NOT_LATER = "2017-05-08T23:00:00Z";
        assertFalse(DateUtility.dateIsAfterOrEqualsGivenDate(DATE_NOT_LATER, DATE));
    }
}

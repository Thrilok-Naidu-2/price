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
}

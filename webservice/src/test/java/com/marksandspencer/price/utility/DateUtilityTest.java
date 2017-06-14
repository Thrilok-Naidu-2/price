package com.marksandspencer.price.utility;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DateUtilityTest {

    @Test
    public void shouldGetValidDate() {
        final boolean valid = DateUtility.isDateValidFormat("03/09/1986");
        assertTrue(valid);
    }

    @Test
    public void shouldGetBadDateFormatIsNotValid() {
        final boolean valid = DateUtility.isDateValidFormat("30-12-1200");
        assertFalse(valid);
    }

    @Test
    public void shouldGetValidBecauseEmpty() {
        final boolean valid = DateUtility.isDateValidFormat(null);
        assertTrue(valid);
    }

}

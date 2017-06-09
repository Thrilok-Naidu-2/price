package com.marksandspencer.price.utility;

import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;

public class DateUtilityTest {

    @Test
    public void shouldGeDateFormatIsCorrect() {
        final String validateMsg = DateUtility.isDateValidFormat("03/09/1986", "23/09/1977");
        assertThat(validateMsg.isEmpty(), is(true));
    }

    @Test
    public void shouldGetBadDateFormaIsMalformed() {
        final String validateMsg = DateUtility.isDateValidFormat("56/99/900", "30-12-1200");
        assertNotNull(validateMsg);
        assertThat(validateMsg, is("56/99/900 30-12-1200 Invalid Date Format"));
    }
}

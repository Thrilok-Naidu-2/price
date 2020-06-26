package com.marksandspencer.helper.price;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.text.ParseException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Data Reconciliation Helper Test")
public class DataReconciliationHelperTest {

    public static final String IDOC_NUMBER1 = "0000001643171231";

    public static final String IDOC_NUMBER3 = "0000001643171331";

    public static final String IDOC_NUMBER4 = "0000001643171431";

    public static final String IDOC_NUMBER5 = "0000001643171531";

    public static final String IDOC_NUMBER6 = "0000001643171631";

    public static final String DATE_TIME_STRING_1 = "11.11.2011 00:00:00";

    public static final String TIMESTAMP = "2011-11-11T00:00:00Z";

    public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";

    public static final Instant START_TIME = DataReconciliationHelper.getInstantForDateTime("12.10.2018 05:10:47", DATETIME_PATTERN);

    public static final Instant END_TIME = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:12:17", DATETIME_PATTERN);

    public static final Instant EXPECTED_START_TIME = DataReconciliationHelper.getInstantForDateTime("11.10.2018 00:00:00", DATETIME_PATTERN);

    public static final Instant EXPECTED_END_TIME = DataReconciliationHelper.getInstantForDateTime("12.10.2018 23:59:59", DATETIME_PATTERN);

    @Test
    @DisplayName("Should Return Additional Records From Lists")
    public void shouldReturnAdditionalRecordsFromLists() throws IOException, ParseException {
        List<String> list1;
        List<String> list2;
        List<String> onlyInList1;
        List<String> onlyInList2;
        list1 = new ArrayList<>();
        onlyInList1 = new ArrayList<>();
        onlyInList2 = new ArrayList<>();
        list1.add(IDOC_NUMBER1);
        list1.add(IDOC_NUMBER3);
        list1.add(IDOC_NUMBER4);
        list1.add(IDOC_NUMBER5);
        list2 = new ArrayList<>();
        list2.add(IDOC_NUMBER1);
        list2.add(IDOC_NUMBER3);
        list2.add(IDOC_NUMBER4);
        list2.add(IDOC_NUMBER6);
        DataReconciliationHelper.compareSortedLists(list1, list2, onlyInList1, onlyInList2);
        assertThat(onlyInList1.size(), is(1));
        assertThat(onlyInList1.get(0), is(IDOC_NUMBER5));
        assertThat(onlyInList2.size(), is(1));
        assertThat(onlyInList2.get(0), is(IDOC_NUMBER6));
    }

    @Test
    @DisplayName("Should Return No Additional Records Data")
    public void shouldReturnNoAdditionalRecordsData() throws IOException, ParseException {
        List<String> list1;
        List<String> list2;
        List<String> onlyInList1;
        List<String> onlyInList2;
        list1 = new ArrayList<>();
        onlyInList1 = new ArrayList<>();
        onlyInList2 = new ArrayList<>();
        list1.add(IDOC_NUMBER1);
        list1.add(IDOC_NUMBER3);
        list1.add(IDOC_NUMBER4);
        list1.add(IDOC_NUMBER6);
        list2 = new ArrayList<>();
        list2.add(IDOC_NUMBER1);
        list2.add(IDOC_NUMBER3);
        list2.add(IDOC_NUMBER4);
        list2.add(IDOC_NUMBER6);
        DataReconciliationHelper.compareSortedLists(list1, list2, onlyInList1, onlyInList2);
        assertThat(onlyInList1.size(), is(0));
        assertThat(onlyInList1.size(), is(0));
    }

    @Test
    @DisplayName("Test Get Instant For Date Time If Date Time Is Correct Value")
    public void testGetInstantForDateTimeIfDateTimeIsCorrectValue() {
        assertEquals(DataReconciliationHelper.getInstantForDateTime(DATE_TIME_STRING_1, DATETIME_PATTERN).toString(), TIMESTAMP);
    }

    @Test
    @DisplayName("Test Get Instant For Date Time I Throw Exception For Wrong Date")
    public void testGetInstantForDateTimeIThrowExceptionForWrongDate() {
        assertThrows(DateTimeParseException.class, () -> {
            assertEquals(DataReconciliationHelper.getInstantForDateTime("11.11.2011 11.11:11", DATETIME_PATTERN).toString(), TIMESTAMP);
        });
    }

    @Test
    @DisplayName("Test Get Long For String Correct Value")
    public void testGetLongForStringCorrectValue() {
        assertEquals(1458L, DataReconciliationHelper.getLongForString("1458"));
    }

    @Test
    @DisplayName("Test Get Long For String Empty Value")
    public void testGetLongForStringEmptyValue() {
        assertEquals(0L, DataReconciliationHelper.getLongForString(""));
    }

    @Test
    @DisplayName("Test Get Long For String")
    public void testGetLongForString() {
        assertEquals(0L, DataReconciliationHelper.getLongForString(null));
    }

    @Test
    @DisplayName("Test Reset From Date Time To Previous Day")
    public void testResetFromDateTimeToPreviousDay() {
        assertEquals(EXPECTED_START_TIME, DataReconciliationHelper.resetFromDateTimeToPreviousDay(START_TIME));
    }

    @Test
    @DisplayName("Test Reset To Date Time To Max")
    public void testResetToDateTimeToMax() {
        assertEquals(EXPECTED_END_TIME, DataReconciliationHelper.resetToDateTimeToMax(END_TIME));
    }
}

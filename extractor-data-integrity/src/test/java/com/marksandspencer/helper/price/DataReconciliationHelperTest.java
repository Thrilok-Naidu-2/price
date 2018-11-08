package com.marksandspencer.helper.price;

import org.junit.Test;
import java.io.IOException;
import java.text.ParseException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertEquals;

public class DataReconciliationHelperTest {

	public static final String IDOC_NUMBER1 = "0000001643171231";

	public static final String IDOC_NUMBER3 = "0000001643171331";

	public static final String IDOC_NUMBER4 = "0000001643171431";

	public static final String IDOC_NUMBER5 = "0000001643171531";

	public static final String IDOC_NUMBER6 = "0000001643171631";

	public static final String DATE_TIME_STRING_1 = "11.11.2011 00:00:00";

	public static final String TIMESTAMP = "2011-11-11T00:00:00Z";

	public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";

	public static final List<String> IDOCS_LIST_FROM_SAP = Arrays.asList(IDOC_NUMBER1, IDOC_NUMBER3, IDOC_NUMBER4, IDOC_NUMBER5, IDOC_NUMBER6);

	public static final Instant DATE_FROM = Instant.now();

	public static final Instant DATE_TO = DATE_FROM.plusSeconds(60);

	public static final String EXP_AGG_RESULT = "{ \"aggregate\" : \"__collection__\", \"pipeline\" : [ "
			+ "{ \"$match\" : { \"priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.idocNumber\" : "
			+ "{ \"$in\" : [ \"" + IDOC_NUMBER1 + "\" , \"" + IDOC_NUMBER3 + "\" , \"" + IDOC_NUMBER4 + "\" , \"" + IDOC_NUMBER5 + "\" , \"" + IDOC_NUMBER6 + "\"]}}}, "
			+ "{ \"$unwind\" : \"$priceHierarchies\"}, { \"$unwind\" : \"$priceHierarchies.priceByUnitOfPriceList\"}, "
			+ "{ \"$unwind\" : \"$priceHierarchies.priceByUnitOfPriceList.priceByCurrency\"}, "
			+ "{ \"$unwind\" : \"$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList\"}, "
			+ "{ \"$match\" : { \"priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated\" : "
			+ "{ \"$gte\" : { $java : " + DATE_FROM + " }, \"$lt\" : { $java : " + DATE_TO + " } } } }, "
			+ "{ \"$project\" : { \"productId\" : 1 , \"idocNumber\" : \"$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.idocNumber\" , "
			+ "\"lastUpdated\" : \"$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.reconciliationData.lastUpdated\" , \"nodeId\" : \"$priceHierarchies.nodeId\" , "
			+ "\"conditionTypeSap\" : \"$priceHierarchies.priceByUnitOfPriceList.priceByCurrency.mergedPriceInfoList.conditionTypeSap\" , \"unitOfPrice\" : \"$priceHierarchies.priceByUnitOfPriceList.unitOfPrice\"}} ] }";


	@Test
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
	public void testGetInstantForDateTimeIfDateTimeIsCorrectValue() {
		assertEquals(DataReconciliationHelper.getInstantForDateTime(DATE_TIME_STRING_1, DATETIME_PATTERN).toString(), TIMESTAMP);
	}

	@Test(expected = DateTimeParseException.class)
	public void testGetInstantForDateTimeIThrowExceptionForWrongDate() {
		assertEquals(DataReconciliationHelper.getInstantForDateTime("11.11.2011 11.11:11", DATETIME_PATTERN).toString(), TIMESTAMP);
	}

	@Test
	public void testGetLongForStringCorrectValue() {
		assertEquals(1458L, DataReconciliationHelper.getLongForString("1458"));
	}

	@Test
	public void testGetLongForStringEmptyValue() {
		assertEquals(0L, DataReconciliationHelper.getLongForString(""));
	}

	@Test
	public void testGetLongForString() {
		assertEquals(0L, DataReconciliationHelper.getLongForString(null));
	}

	@Test
	public void testGetPriceDataUpdatedBetweenDatesQuery() {
		assertEquals(DataReconciliationHelper.getPriceDataUpdatedBetweenDatesQuery(DATE_FROM, DATE_TO, IDOCS_LIST_FROM_SAP).toString(), EXP_AGG_RESULT);
	}
}

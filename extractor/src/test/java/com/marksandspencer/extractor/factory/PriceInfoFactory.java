package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PriceInfoFactory {

	private  static final String RETAIL = "RETAIL";

	private  static final String CURRENCY = "GBP";

	private static final LocalDate END_OF_DATE = LocalDate.parse("9999-12-31");

	private  static final String TEMP_PRICE_REDUCTION = "TPR";

	private static final String amount = "20.00";


	public static List<PriceInfo> getNewPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().plus(11, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		secondPriceInfo.setAmount(new BigDecimal(10.00));
		secondPriceInfo.setPriceTypeCondition(TEMP_PRICE_REDUCTION);
		secondPriceInfo.setCurrency(CURRENCY);

		final PriceInfo thirdPriceInfo = new PriceInfo();
		thirdPriceInfo.setValidFrom(LocalDate.now().plus(11, ChronoUnit.DAYS));
		thirdPriceInfo.setValidTo(END_OF_DATE);
		thirdPriceInfo.setAmount(new BigDecimal(10.00));
		thirdPriceInfo.setPriceTypeCondition(RETAIL);
		thirdPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		priceInfos.add(secondPriceInfo);
		priceInfos.add(thirdPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getExpectedArrangedPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().plus(11, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		secondPriceInfo.setAmount(new BigDecimal(10.00));
		secondPriceInfo.setPriceTypeCondition(TEMP_PRICE_REDUCTION);
		secondPriceInfo.setCurrency(CURRENCY);

		final PriceInfo thirdPriceInfo = new PriceInfo();
		thirdPriceInfo.setValidFrom(LocalDate.now().plus(21, ChronoUnit.DAYS));
		thirdPriceInfo.setValidTo(END_OF_DATE);
		thirdPriceInfo.setAmount(new BigDecimal(10.00));
		thirdPriceInfo.setPriceTypeCondition(RETAIL);
		thirdPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		priceInfos.add(secondPriceInfo);
		priceInfos.add(thirdPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPrice() {
		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().minus(11, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		secondPriceInfo.setAmount(new BigDecimal(10.00));
		secondPriceInfo.setPriceTypeCondition(TEMP_PRICE_REDUCTION);
		secondPriceInfo.setCurrency(CURRENCY);

		final PriceInfo thirdPriceInfo = new PriceInfo();
		thirdPriceInfo.setValidFrom(LocalDate.now().minus(11, ChronoUnit.DAYS));
		thirdPriceInfo.setValidTo(END_OF_DATE);
		thirdPriceInfo.setAmount(new BigDecimal(10.00));
		thirdPriceInfo.setPriceTypeCondition(RETAIL);
		thirdPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(secondPriceInfo);
		priceInfos.add(thirdPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getExpectedNewPriceInfoWithOneTemporaryPriceReductionAndOneRetailPrice() {
		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().minus(11, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		secondPriceInfo.setAmount(new BigDecimal(10.00));
		secondPriceInfo.setPriceTypeCondition(TEMP_PRICE_REDUCTION);
		secondPriceInfo.setCurrency(CURRENCY);

		final PriceInfo thirdPriceInfo = new PriceInfo();
		thirdPriceInfo.setValidFrom(LocalDate.now().plus(21, ChronoUnit.DAYS));
		thirdPriceInfo.setValidTo(END_OF_DATE);
		thirdPriceInfo.setAmount(new BigDecimal(10.00));
		thirdPriceInfo.setPriceTypeCondition(RETAIL);
		thirdPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(secondPriceInfo);
		priceInfos.add(thirdPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPrice() {

		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(11, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(TEMP_PRICE_REDUCTION);
		firstPriceInfo.setCurrency(CURRENCY);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().minus(11, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(LocalDate.now().plus(30, ChronoUnit.DAYS));
		secondPriceInfo.setAmount(new BigDecimal(10.00));
		secondPriceInfo.setPriceTypeCondition(RETAIL);
		secondPriceInfo.setCurrency(CURRENCY);

		final PriceInfo thirdPriceInfo = new PriceInfo();
		thirdPriceInfo.setValidFrom(LocalDate.now().plus(31, ChronoUnit.DAYS));
		thirdPriceInfo.setValidTo(END_OF_DATE);
		thirdPriceInfo.setAmount(new BigDecimal(10.00));
		thirdPriceInfo.setPriceTypeCondition(RETAIL);
		thirdPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		priceInfos.add(secondPriceInfo);
		priceInfos.add(thirdPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getExpectedNewPriceInfoProductsWithOneTemporaryPriceReductionAndTwoRetailPrice() {

		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(11, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(TEMP_PRICE_REDUCTION);
		firstPriceInfo.setCurrency(CURRENCY);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().plus(21, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(LocalDate.now().plus(30, ChronoUnit.DAYS));
		secondPriceInfo.setAmount(new BigDecimal(10.00));
		secondPriceInfo.setPriceTypeCondition(RETAIL);
		secondPriceInfo.setCurrency(CURRENCY);

		final PriceInfo thirdPriceInfo = new PriceInfo();
		thirdPriceInfo.setValidFrom(LocalDate.now().plus(31, ChronoUnit.DAYS));
		thirdPriceInfo.setValidTo(END_OF_DATE);
		thirdPriceInfo.setAmount(new BigDecimal(10.00));
		thirdPriceInfo.setPriceTypeCondition(RETAIL);
		thirdPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		priceInfos.add(secondPriceInfo);
		priceInfos.add(thirdPriceInfo);

		return priceInfos;
	}



	public static List<PriceInfo> getNewPriceInfoWithDatesSameAsExistingPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getExpectedPriceInfoWithDatesSameAsNewPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getActualPriceInfoWithDatesSameAsNewPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getNewPriceInfoWitValidFromhDateSameAsExistingPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(4, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(END_OF_DATE);
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getExpectedPriceInfoWithValidFromDateSameAsNewPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(4, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().minus(3, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getActualPriceInfoWithValidFromDateSameAsNewPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(4, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(END_OF_DATE);
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getNewPriceInfoWithDatesSameAsExistingPriceInfoAndDifferentAmount() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getExpectedPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(10.00));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getActualPriceInfoWithDatesSameAsNewPriceInfoAndDifferentAmount() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getExistingPriceInfoWithFutureDate() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().plus(60, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(END_OF_DATE);
		firstPriceInfo.setAmount(new BigDecimal("10"));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getNewPriceInfoWithFutureDate() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().plus(30, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(END_OF_DATE);
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getActualNewPriceInfoWithFutureDate() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().plus(30, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(END_OF_DATE);
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}



	public static List<PriceInfo> getNewPriceInfoProductsWithPastCurrentAndFutureRecords() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(60, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().minus(30, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().minus(29, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		secondPriceInfo.setAmount(new BigDecimal(amount));
		secondPriceInfo.setPriceTypeCondition(RETAIL);
		secondPriceInfo.setCurrency(CURRENCY);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		priceInfos.add(secondPriceInfo);

		return priceInfos;
	}

	public static List<PriceInfo> getExpectedPriceInfoProductsWithPastCurrentAndFutureRecords() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().minus(29, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(LocalDate.now().plus(10, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(amount));
		firstPriceInfo.setPriceTypeCondition(RETAIL);
		firstPriceInfo.setCurrency(CURRENCY);



		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);

		return priceInfos;
	}


}

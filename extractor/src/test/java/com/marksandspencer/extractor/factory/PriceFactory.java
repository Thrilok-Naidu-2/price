package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PriceFactory {

	private static final LocalDate validFrom = LocalDate.parse("2017-05-12");

	private static final LocalDate validTo = LocalDate.parse("9999-12-31");

	private static final String amount = "30.00";

	private static final String currency = "GBP";

	private static final String fullPriceTypeIndicator = "RETAIL";

	private static final String productId = "000000060121084006";

	private static final LocalDate firstValidFrom = LocalDate.parse("2017-02-24");

	private static final LocalDate firstValidTo = LocalDate.parse("2017-07-29");

	private static final String firstAmount = "13.00";

	private static final String secondAmount = "23.00";

	private static final LocalDate secondValidFrom = LocalDate.parse("2017-07-30");

	private static final LocalDate secondValidTo = LocalDate.parse("2017-08-29");

	private static final LocalDate thirdValidFrom = LocalDate.parse("2017-08-30");

	private static final LocalDate thirdValidTo = LocalDate.parse("2017-09-29");

	private static final LocalDate fourthValidFrom = LocalDate.parse("2017-09-30");

	private static final LocalDate endOfDate = LocalDate.parse("9999-12-31");

	private static final Instant createdTimestamp = InstantUtils.fromIsoDateTime("2017-05-12T08:40:13");

	public static Price getPriceWithMainChainSite() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(validFrom);
		newPriceInfo.setValidTo(validTo);
		newPriceInfo.setAmount(new BigDecimal(amount));
		newPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		newPriceInfo.setCurrency(currency);

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.MAINCHAIN);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId(productId);
		newPrice.setCreatedTimeStamp(InstantUtils.fromIsoDateTime("2017-05-12T06:01:13"));
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static Price getPriceWithMainChainSiteAndTpr() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.parse("2017-02-24"));
		firstPriceInfo.setValidTo(LocalDate.parse("2017-09-29"));
		firstPriceInfo.setAmount(new BigDecimal("13.00"));
		firstPriceInfo.setPriceTypeCondition("TPR");
		firstPriceInfo.setCurrency(currency);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.parse("2017-09-30"));
		secondPriceInfo.setValidTo(LocalDate.parse("9999-12-31"));
		secondPriceInfo.setAmount(new BigDecimal("23.00"));
		secondPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		secondPriceInfo.setCurrency(currency);

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(firstPriceInfo);
		priceInfoList.add(secondPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.MAINCHAIN);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId(productId);
		newPrice.setCreatedTimeStamp(InstantUtils.fromIsoDateTime("2017-05-12T08:39:13"));
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static Price getPriceWithCurrentAndFutureDatedRecords() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.parse("2017-05-12"));
		firstPriceInfo.setValidTo(LocalDate.parse("2017-06-12"));
		firstPriceInfo.setAmount(new BigDecimal("30.00"));
		firstPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		firstPriceInfo.setCurrency(currency);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.parse("2017-06-13"));
		secondPriceInfo.setValidTo(LocalDate.parse("9999-12-31"));
		secondPriceInfo.setAmount(new BigDecimal("19.50"));
		secondPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		secondPriceInfo.setCurrency(currency);

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(firstPriceInfo);
		priceInfoList.add(secondPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.MAINCHAIN);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId(productId);
		newPrice.setCreatedTimeStamp(InstantUtils.fromIsoDateTime("2017-07-03T07:46:57"));
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static Price getPriceWithMainChainAndOutletSite() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(validFrom);
		newPriceInfo.setValidTo(validTo);
		newPriceInfo.setAmount(new BigDecimal(amount));
		newPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		newPriceInfo.setCurrency(currency);

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy mainchainHierarchy = new PriceHierarchy();
		mainchainHierarchy.setHierarchyType(Constant.MAINCHAIN);
		mainchainHierarchy.setPriceInfoList(priceInfoList);

		final PriceHierarchy outletHierarchy = new PriceHierarchy();
		outletHierarchy.setHierarchyType(Constant.OUTLET);
		outletHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(mainchainHierarchy);
		priceHierarchyList.add(outletHierarchy);


		final Price newPrice  = new Price();
		newPrice.setProductId(productId);
		newPrice.setCreatedTimeStamp(InstantUtils.fromIsoDateTime("2017-05-12T07:01:13"));
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static Price getPriceWithMainChainAndOutOfSequenceOutletSite() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(validFrom);
		newPriceInfo.setValidTo(validTo);
		newPriceInfo.setAmount(new BigDecimal(amount));
		newPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		newPriceInfo.setCurrency(currency);

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy mainchainHierarchy = new PriceHierarchy();
		mainchainHierarchy.setHierarchyType(Constant.MAINCHAIN);
		mainchainHierarchy.setPriceInfoList(priceInfoList);

		final PriceHierarchy outletHierarchy = new PriceHierarchy();
		outletHierarchy.setHierarchyType(Constant.OUTLET);
		outletHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(mainchainHierarchy);
		priceHierarchyList.add(outletHierarchy);


		final Price newPrice  = new Price();
		newPrice.setProductId(productId);
		newPrice.setCreatedTimeStamp(InstantUtils.fromIsoDateTime("2017-05-12T05:01:13"));
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static Price getExistingPrice() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(LocalDate.now().minus(10, ChronoUnit.DAYS));
		newPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		newPriceInfo.setAmount(new BigDecimal("33.00"));
		newPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		newPriceInfo.setCurrency("GBP");

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.OUTLET);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId("1001");
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static Price getExistingPriceWithSameHierarchyType() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(LocalDate.now().minus(10, ChronoUnit.DAYS));
		newPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		newPriceInfo.setAmount(new BigDecimal("33.00"));
		newPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		newPriceInfo.setCurrency("GBP");

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.MAINCHAIN);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId("1001");
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	//Factory to Test Date Split
	public static Price getPriceWithMainChainHierarchyTypeAndPastAndFutureDates() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(firstValidFrom);
		firstPriceInfo.setValidTo(firstValidTo);
		firstPriceInfo.setAmount(new BigDecimal(firstAmount));
		firstPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		firstPriceInfo.setCurrency(currency);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(secondValidFrom);
		secondPriceInfo.setValidTo(secondValidTo);
		secondPriceInfo.setAmount(new BigDecimal(secondAmount));
		secondPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		secondPriceInfo.setCurrency(currency);

		final PriceInfo thirdPriceInfo = new PriceInfo();
		thirdPriceInfo.setValidFrom(thirdValidFrom);
		thirdPriceInfo.setValidTo(thirdValidTo);
		thirdPriceInfo.setAmount(new BigDecimal(firstAmount));
		thirdPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		thirdPriceInfo.setCurrency(currency);

		final PriceInfo fourthPriceInfo = new PriceInfo();
		fourthPriceInfo.setValidFrom(fourthValidFrom);
		fourthPriceInfo.setValidTo(endOfDate);
		fourthPriceInfo.setAmount(new BigDecimal(secondAmount));
		fourthPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		fourthPriceInfo.setCurrency(currency);

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(firstPriceInfo);
		priceInfoList.add(secondPriceInfo);
		priceInfoList.add(thirdPriceInfo);
		priceInfoList.add(fourthPriceInfo);


		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.MAINCHAIN);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId(productId);
		newPrice.setCreatedTimeStamp(createdTimestamp);
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static List<PriceInfo> getExistingPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(firstValidFrom);
		firstPriceInfo.setValidTo(endOfDate);
		firstPriceInfo.setAmount(new BigDecimal(firstAmount));
		firstPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		firstPriceInfo.setCurrency(currency);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getNewPriceInfo() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(LocalDate.now().plus(2, ChronoUnit.DAYS));
		firstPriceInfo.setValidTo(endOfDate);
		firstPriceInfo.setAmount(new BigDecimal(firstAmount));
		firstPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		firstPriceInfo.setCurrency(currency);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		return priceInfos;
	}

	public static List<PriceInfo> getMergedPriceInfoDates() {
		final PriceInfo firstPriceInfo = new PriceInfo();
		firstPriceInfo.setValidFrom(firstValidFrom);
		firstPriceInfo.setValidTo(LocalDate.now().plus(1, ChronoUnit.DAYS));
		firstPriceInfo.setAmount(new BigDecimal(firstAmount));
		firstPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		firstPriceInfo.setCurrency(currency);

		final PriceInfo secondPriceInfo = new PriceInfo();
		secondPriceInfo.setValidFrom(LocalDate.now().plus(2, ChronoUnit.DAYS));
		secondPriceInfo.setValidTo(endOfDate);
		secondPriceInfo.setAmount(new BigDecimal(firstAmount));
		secondPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		secondPriceInfo.setCurrency(currency);

		List<PriceInfo> priceInfos = new ArrayList<>();
		priceInfos.add(firstPriceInfo);
		priceInfos.add(secondPriceInfo);
		return priceInfos;

	}

	public static List<PriceHierarchy> getFilteredPriceWithOutletSite() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(validFrom);
		newPriceInfo.setValidTo(validTo);
		newPriceInfo.setAmount(new BigDecimal(amount));
		newPriceInfo.setPriceTypeCondition(fullPriceTypeIndicator);
		newPriceInfo.setCurrency(currency);

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);



		final PriceHierarchy outletHierarchy = new PriceHierarchy();
		outletHierarchy.setHierarchyType(Constant.OUTLET);
		outletHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(outletHierarchy);

		return priceHierarchyList;
	}

	public static List<Price> getPriceList(final Price newPrice) {
		final List<Price> newPriceList = new ArrayList<>();
		newPriceList.add(newPrice);
		return  newPriceList;
	}
}

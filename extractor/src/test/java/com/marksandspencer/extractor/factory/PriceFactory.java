package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PriceFactory {

	public static Price getPrice() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(LocalDate.now().minus(10, ChronoUnit.DAYS));
		newPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		newPriceInfo.setAmount(new BigDecimal("33.00"));
		newPriceInfo.setPriceTypeIndicator("F");
		newPriceInfo.setCurrency("GBP");

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.mainchain);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId("1001");
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static Price getExistingPrice() {
		final PriceInfo newPriceInfo = new PriceInfo();
		newPriceInfo.setValidFrom(LocalDate.now().minus(10, ChronoUnit.DAYS));
		newPriceInfo.setValidTo(LocalDate.now().plus(20, ChronoUnit.DAYS));
		newPriceInfo.setAmount(new BigDecimal("33.00"));
		newPriceInfo.setPriceTypeIndicator("F");
		newPriceInfo.setCurrency("GBP");

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.outlet);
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
		newPriceInfo.setPriceTypeIndicator("F");
		newPriceInfo.setCurrency("GBP");

		final List<PriceInfo> priceInfoList = new ArrayList<>();
		priceInfoList.add(newPriceInfo);

		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(Constant.mainchain);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final List<PriceHierarchy> priceHierarchyList = new ArrayList<>();
		priceHierarchyList.add(priceHierarchy);

		final Price newPrice  = new Price();
		newPrice.setProductId("1001");
		newPrice.setPriceHierarchies(priceHierarchyList);

		return newPrice;
	}

	public static List<Price> getPriceList(final Price newPrice) {
		final List<Price> newPriceList = new ArrayList<>();
		newPriceList.add(newPrice);
		return  newPriceList;
	}
}

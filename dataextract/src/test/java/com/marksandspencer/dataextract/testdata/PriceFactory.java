package com.marksandspencer.dataextract.testdata;


import com.marksandspencer.dataextract.domain.Price;

import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;



import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;


public class PriceFactory {


	public static List<Price> buildPriceDataAsList() {

		LocalDate today = LocalDate.now();

		LocalDate historicEndDate = today.minusDays(2);

		LocalDate futureEndDate = today.plusDays(2);
		Price price1 = createDefaultPrice("10001", futureEndDate);
		Price price2 = createDefaultPrice("10002", futureEndDate);
		Price price3 = createDefaultPrice("10003", historicEndDate);

		return asList(price1, price2, price3);

	}

	public static Price createDefaultPrice(final String productId, LocalDate validToDate) {
        final Price price = new Price();
		price.setProductId(productId);


        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(new BigDecimal(10090));
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(validToDate);
		priceInfo.setCurrency("GBP");
		priceInfo.setPriceTypeCondition("priceTypeIndicator");
        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
		final PriceHierarchy salesOrgPriceHierarchy = new PriceHierarchy();
		salesOrgPriceHierarchy.setLevel("PRICELIST");
		salesOrgPriceHierarchy.setPriceInfoList(priceInfoList);
		salesOrgPriceHierarchy.setNodeId("6000");

		final PriceHierarchy priceListPriceHierarchy = new PriceHierarchy();
		priceListPriceHierarchy.setLevel("PRICELIST");
		priceListPriceHierarchy.setPriceInfoList(priceInfoList);
		priceListPriceHierarchy.setNodeId("6000");

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(salesOrgPriceHierarchy);
		priceHierarchies.add(priceListPriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);

		return price;
	}

}

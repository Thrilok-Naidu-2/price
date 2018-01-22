package com.marksandspencer.dataextract.testdata;


import com.marksandspencer.dataextract.domain.Price;

import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;



import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;


public class PriceFactory {


	public static Price createDefaultPrice(final String productId) {
        final Price price = new Price();
		price.setProductId(productId);


        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount(new BigDecimal(10090));
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setCurrency("Euro");
		priceInfo.setPriceTypeCondition("priceTypeIndicator");
        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setLevel("PRICELIST");
		priceHierarchy.setPriceInfoList(priceInfoList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);

        price.setPriceHierarchies(priceHierarchies);

		return price;
	}

}

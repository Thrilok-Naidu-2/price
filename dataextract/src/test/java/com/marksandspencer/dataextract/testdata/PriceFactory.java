package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceByCurrency;
import com.marksandspencer.dataextract.domain.PriceByUnitOfPrice;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.WholesalePrice;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

public class PriceFactory {

	//private static final String PRICELIST = "PRICELIST";

	//private static final String ORGANISATION = "ORGANISATION";

	private static final String BP_SALESORG = "6000";

	private static final String BP_PRICELIST = "21";

	private static final String STORE_NODE_ID = "5526";

	private static final String CURRENCY_GBP = "GBP";

	//private static final String STORE = "STORE";

	public static List<RetailPrice> buildRetailPriceDataAsList() {

		LocalDate today = LocalDate.now();

		LocalDate historicEndDate = today.minusDays(2);

		LocalDate futureEndDate = today.plusDays(2);
		RetailPrice price1 = createDefaultRetailPrice("10001", futureEndDate);
		RetailPrice price2 = createDefaultRetailPrice("10002", futureEndDate);
		RetailPrice price3 = createDefaultRetailPrice("10003", historicEndDate);

		return asList(price1, price2, price3);

	}

	public static List<Price> buildWholesalePriceDataAsList() {

		LocalDate today = LocalDate.now();

		LocalDate historicEndDate = today.minusDays(2);

		LocalDate futureEndDate = today.plusDays(2);
		Price price1 = createDefaultWholesalePrice("10001", futureEndDate);
		Price price2 = createDefaultWholesalePrice("10002", futureEndDate);
		Price price3 = createDefaultWholesalePrice("10003", historicEndDate);

		return asList(price1, price2, price3);

	}

	public static RetailPrice createDefaultRetailPrice(final String productId, LocalDate validToDate) {

		LocalDate startDate = LocalDate.now();

		startDate = startDate.minusDays(99);

        final RetailPrice price = new RetailPrice();
		price.setProductId(productId);

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate);
		final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, "5000");
		final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  "20");
		final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  STORE_NODE_ID);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(salesOrgPriceHierarchy);
		priceHierarchies.add(priceListPriceHierarchy);
		priceHierarchies.add(storePriceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
        price.setCreatedTimeStamp(Instant.now());

		return price;
	}

	public static WholesalePrice createDefaultWholesalePrice(final String productId, LocalDate validToDate) {

		LocalDate startDate = LocalDate.now();

		startDate = startDate.minusDays(99);

		final WholesalePrice price = new WholesalePrice();
		price.setProductId(productId);

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate);
		final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, BP_SALESORG);
		final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, BP_PRICELIST);
		final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, STORE_NODE_ID);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(salesOrgPriceHierarchy);
		priceHierarchies.add(priceListPriceHierarchy);
		priceHierarchies.add(storePriceHierarchy);

		price.setPriceHierarchies(priceHierarchies);
		price.setCreatedTimeStamp(Instant.now());

		return price;
	}

	private static List<PriceByUnitOfPrice> createPriceByUnitOfPriceList(final LocalDate validToDate, final LocalDate startDate) {
		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();

		final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
		priceByUnitOfPrice.setActive(true);
		priceByUnitOfPrice.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);

		final List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList(validToDate, startDate);

		priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
		priceByUnitOfPriceList.add(priceByUnitOfPrice);
		return priceByUnitOfPriceList;
	}

	private static List<PriceByCurrency> createPriceByCurrencyList(final LocalDate validToDate, final LocalDate startDate) {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();

		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setCurrency(CURRENCY_GBP);
		priceByCurrency.setPriceInfoList(getPriceInfos(validToDate, startDate));

		priceByCurrencyList.add(priceByCurrency);
		return priceByCurrencyList;
	}

	private static ArrayList<PriceInfo> getPriceInfos(final LocalDate validToDate, final LocalDate startDate) {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setValidFrom(startDate);
		priceInfo.setValidTo(validToDate);
		priceInfo.setAmount("10090");
		priceInfo.setConditionType(PriceEnums.ConditionType.TPR);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
		priceInfo.setMarkdownIndicator(false);
		priceInfo.setUnitQty(0);
		final ArrayList<PriceInfo> priceInfoList = new ArrayList();
		priceInfoList.add(priceInfo);
		return priceInfoList;
	}

	public static RetailPrice createSalesOrgPriceListPrice(final String productId, LocalDate validToDate) {

		LocalDate startDate = LocalDate.now();

		startDate = startDate.minusDays(99);

		final RetailPrice price = new RetailPrice();
		price.setProductId(productId);

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate);

		final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  BP_SALESORG);
		final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, BP_PRICELIST);
		final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, STORE_NODE_ID);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(salesOrgPriceHierarchy);
		priceHierarchies.add(priceListPriceHierarchy);
		priceHierarchies.add(storePriceHierarchy);

		price.setPriceHierarchies(priceHierarchies);
		price.setCreatedTimeStamp(Instant.now());

		return price;
	}


	public static RetailPrice createSinglePriceListPrice(final String productId, LocalDate validToDate) {

		LocalDate startDate = LocalDate.now();

		startDate = startDate.minusDays(99);

		final RetailPrice price = new RetailPrice();
		price.setProductId(productId);

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceList(validToDate, startDate);

		final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList,  BP_SALESORG);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(salesOrgPriceHierarchy);
		price.setPriceHierarchies(priceHierarchies);
		price.setCreatedTimeStamp(Instant.now());

		return price;
	}

	private static PriceHierarchy createPriceHierarchy(final List<PriceByUnitOfPrice> priceByUnitOfPriceList, String nodeId) {
		final PriceHierarchy salesOrgPriceHierarchy = new PriceHierarchy();
		if (nodeId.equalsIgnoreCase(BP_SALESORG)) {
			salesOrgPriceHierarchy.setLevel(PriceEnums.Level.ORGANISATION);
		} else if (nodeId.equalsIgnoreCase(BP_PRICELIST)) {
			salesOrgPriceHierarchy.setLevel(PriceEnums.Level.PRICELIST);
		} else if (nodeId.equalsIgnoreCase(STORE_NODE_ID)) {
			salesOrgPriceHierarchy.setLevel(PriceEnums.Level.STORE);
		}

		salesOrgPriceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
		salesOrgPriceHierarchy.setNodeId(nodeId);
		return salesOrgPriceHierarchy;
	}
}

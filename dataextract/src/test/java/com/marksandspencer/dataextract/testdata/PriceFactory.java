package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceByUnitOfPrice;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.domain.WholesalePrice;
import com.marksandspencer.dataextract.domain.PriceInfo;
import com.marksandspencer.dataextract.domain.PriceByCurrency;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

public class PriceFactory {

	private static final String PRICELIST = "PRICELIST";

	private static final String ORGANISATION = "ORGANISATION";

	private static final String BP_SALESORG = "6000";

	private static final String BP_PRICELIST = "21";

	private static final String STORE_NODE_ID = "5526";

	private static final String STORE = "STORE";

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
		final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, PRICELIST, "5000");
		final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, PRICELIST, "20");
		final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, STORE, STORE_NODE_ID);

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
		final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, ORGANISATION, BP_SALESORG);
		final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, PRICELIST, BP_PRICELIST);
		final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, STORE, STORE_NODE_ID);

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
		priceByUnitOfPrice.setPriceInfoList(getPriceInfos(validToDate, startDate));
		priceByUnitOfPriceList.add(priceByUnitOfPrice);
		return priceByUnitOfPriceList;
	}

	private static ArrayList<PriceInfo> getPriceInfos(final LocalDate validToDate, final LocalDate startDate) {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setValidFrom(startDate);
		priceInfo.setValidTo(validToDate);
		List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
		PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setAmount(new BigDecimal(10090));
		priceByCurrency.setCurrency("GBP");
		priceByCurrencies.add(priceByCurrency);
		priceInfo.setPriceByCurrencyList(priceByCurrencies);
		priceInfo.setConditionType("priceTypeIndicator");
		priceInfo.setConditionTypeSap("VKP0");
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

		final PriceHierarchy salesOrgPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, ORGANISATION, BP_SALESORG);
		final PriceHierarchy priceListPriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, PRICELIST, BP_PRICELIST);
		final PriceHierarchy storePriceHierarchy = createPriceHierarchy(priceByUnitOfPriceList, STORE, STORE_NODE_ID);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(salesOrgPriceHierarchy);
		priceHierarchies.add(priceListPriceHierarchy);
		priceHierarchies.add(storePriceHierarchy);

		price.setPriceHierarchies(priceHierarchies);
		price.setCreatedTimeStamp(Instant.now());

		return price;
	}

	private static PriceHierarchy createPriceHierarchy(final List<PriceByUnitOfPrice> priceByUnitOfPriceList, String level, String nodeId) {
		final PriceHierarchy salesOrgPriceHierarchy = new PriceHierarchy();
		if (nodeId.equalsIgnoreCase(BP_SALESORG)) {
			salesOrgPriceHierarchy.setLevel(ORGANISATION);
		} else if (nodeId.equalsIgnoreCase(BP_PRICELIST)) {
			salesOrgPriceHierarchy.setLevel(PRICELIST);
		} else if (nodeId.equalsIgnoreCase(STORE_NODE_ID)) {
			salesOrgPriceHierarchy.setLevel(STORE);
		}

		salesOrgPriceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
		salesOrgPriceHierarchy.setNodeId(nodeId);
		return salesOrgPriceHierarchy;
	}
}

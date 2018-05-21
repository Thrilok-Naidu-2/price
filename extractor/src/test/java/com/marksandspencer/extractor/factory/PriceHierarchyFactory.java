package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;

import java.util.Arrays;
import java.util.List;

public class PriceHierarchyFactory {
	private static final String NODE_ID_Z200 = "1000";

	private static final String NODE_ID_Z205 = "05";

	private static final String NODE_ID_Z531 = "31";

	private static final PriceEnums.UnitOfPrice UNIT_OF_PRICE = PriceEnums.UnitOfPrice.EA;

	private static final boolean IS_ACTIVE_PRICE = true;

	public static PriceHierarchy buildPriceHierarchy(final PriceByUnitOfPrice... pricesByUnitOfPrice) {
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(NODE_ID_Z200);
		priceHierarchy.setLevel(PriceEnums.Level.ORGANISATION);
		priceHierarchy.setPriceByUnitOfPriceList(Arrays.asList(pricesByUnitOfPrice));
		return priceHierarchy;
	}

	public static PriceHierarchy buildPriceHierarchy(final String nodeId, final PriceEnums.Level level, final PriceByUnitOfPrice... pricesByUnitOfPrice) {
		final PriceHierarchy priceHierarchy = buildPriceHierarchy(pricesByUnitOfPrice);
		priceHierarchy.setNodeId(nodeId);
		priceHierarchy.setLevel(level);
		return priceHierarchy;
	}

	public static PriceHierarchy buildPriceHierarchy(final String hierarchyType, final PriceByUnitOfPrice... pricesByUnitOfPrice) {
		final PriceHierarchy priceHierarchy = buildPriceHierarchy(pricesByUnitOfPrice);
		priceHierarchy.setNodeId(hierarchyType);
		return priceHierarchy;
	}

	public static PriceHierarchy buildFilteredPriceWithOutletSite() {
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, PriceByCurrencyFactory.buildPriceByCurrency(PriceInfoFactory.buildPriceInfo()));
		return buildPriceHierarchy(NODE_ID_Z205, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildPriceListPriceHierarchyForVka0(final String nodeId, final PriceInfo... priceInfos) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(priceInfos);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(nodeId, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildPriceListPriceHierarchyForVka0(final PriceInfo... priceInfos) {
		return buildPriceListPriceHierarchyForVka0(NODE_ID_Z205, priceInfos);
	}

	public static PriceHierarchy buildPriceListPriceHierarchy(final String nodeId, final PriceInfo... priceInfos) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfos);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(nodeId, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildPriceListPriceHierarchy(final PriceInfo... priceInfos) {
		return buildPriceListPriceHierarchy(NODE_ID_Z205, priceInfos);
	}

	public static PriceHierarchy buildPriceListPriceHierarchy(final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> mergedPriceInfoList) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(vkp0PriceInfoList, vka0PriceInfoList, mergedPriceInfoList);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(NODE_ID_Z205, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildPriceListPriceHierarchyWithoutMergedPriceInfo(final String nodeId, final PriceInfo... priceInfos) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(priceInfos);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(nodeId, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildPriceListPriceHierarchyWithoutMergedPriceInfo(final PriceInfo... priceInfos) {
		return buildPriceListPriceHierarchyWithoutMergedPriceInfo(NODE_ID_Z205, priceInfos);
	}

	public static PriceHierarchy buildPriceListPriceHierarchyWithCurrentAndFutureDates() {
		return PriceHierarchyFactory.buildPriceListPriceHierarchy(
				new PriceInfoBuilder()
						.validTo(PriceValues.END_OF_2018)
						.lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
						.messageId(PriceValues.MESSAGE_ID_2019)
						.build(),
				new PriceInfoBuilder()
						.validFrom(PriceValues.START_OF_2019)
						.lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
						.messageId(PriceValues.MESSAGE_ID_2019)
						.build()
		);
	}

	public static PriceHierarchy buildPriceListPriceHierarchyWithCurrentAndFutureDatesWithoutMergedPriceInfo() {
		return PriceHierarchyFactory.buildPriceListPriceHierarchyWithoutMergedPriceInfo(
				new PriceInfoBuilder()
						.validTo(PriceValues.END_OF_2018)
						.lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
						.messageId(PriceValues.MESSAGE_ID_2019)
						.build(),
				new PriceInfoBuilder()
						.validFrom(PriceValues.START_OF_2019)
						.lastUpdated(PriceValues.CREATED_TIMESTAMP_START_OF_2019)
						.messageId(PriceValues.MESSAGE_ID_2019)
						.build()
		);
	}

	public static PriceHierarchy buildWholesalePriceListPriceHierarchy(final PriceInfo... priceInfos) {
		return buildPriceListPriceHierarchy(NODE_ID_Z531, priceInfos);
	}

	public static PriceHierarchy buildStorePriceHierarchy(final String hierarchyType, final PriceInfo... priceInfos) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(priceInfos);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(hierarchyType, PriceEnums.Level.STORE, priceByUnitOfPrice);

	}

	public static PriceHierarchy buildStorePriceHierarchyWithoutMergedPriceInfo(final String hierarchyType, final PriceInfo... priceInfos) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(priceInfos);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(hierarchyType, PriceEnums.Level.STORE, priceByUnitOfPrice);

	}

	public static PriceHierarchy buildOrganisationPriceHierarchy(final PriceInfo... priceInfos) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfos);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(NODE_ID_Z200, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildOrganisationPriceHierarchyWithoutMergedPriceInfo(final PriceInfo... priceInfos) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(priceInfos);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency);
		return buildPriceHierarchy(NODE_ID_Z200, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildMulticurrencyOrganisationPriceHierarchy(final String extraCurrency, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
		final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(PriceValues.CURRENCY, priceInfoList);
		final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfoList);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, gbpPriceByCurrency, alternateCurrencyPriceByCurrency);
		return buildPriceHierarchy(NODE_ID_Z200, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildMulticurrencyOrganisationPriceHierarchyWithoutMergedPriceInfo(final String extraCurrency, final List<PriceInfo> priceInfoList, final List<PriceInfo> alternateCurrencyPriceInfoList) {
		final PriceByCurrency gbpPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(PriceValues.CURRENCY, priceInfoList);
		final PriceByCurrency alternateCurrencyPriceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyWithoutMergedPriceInfoList(extraCurrency, alternateCurrencyPriceInfoList);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, gbpPriceByCurrency, alternateCurrencyPriceByCurrency);
		return buildPriceHierarchy(NODE_ID_Z200, PriceEnums.Level.ORGANISATION, priceByUnitOfPrice);
	}

	private static PriceByCurrency mapPriceInfoListToPriceByCurrencyList(final String currency, final List<PriceInfo> priceInfoList) {
		return PriceByCurrencyFactory.buildPriceByCurrency(currency, priceInfoList);
	}

	public static PriceHierarchy buildMulticurrencyPriceListPriceHierarchy(final String extraCurrency, final PriceInfo priceInfo, final PriceInfo alternateCurrencyPriceInfo) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfo);
		final PriceByCurrency priceBySecondCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfo);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency, priceBySecondCurrency);
		return buildPriceHierarchy(NODE_ID_Z205, PriceEnums.Level.PRICELIST, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildMulticurrencyStorePriceHierarchy(final String hierarchyType, final String extraCurrency, final PriceInfo priceInfo, final PriceInfo alternateCurrencyPriceInfo) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrency(priceInfo);
		final PriceByCurrency priceBySecondCurrency = PriceByCurrencyFactory.buildPriceByCurrency(extraCurrency, alternateCurrencyPriceInfo);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency, priceBySecondCurrency);
		return buildPriceHierarchy(hierarchyType, PriceEnums.Level.STORE, priceByUnitOfPrice);
	}

	public static PriceHierarchy buildMulticurrencyStorePriceHierarchyWithVkA0(final String hierarchyType, final String extraCurrency, final PriceInfo priceInfo, final PriceInfo alternateCurrencyPriceInfo) {
		final PriceByCurrency priceByCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(priceInfo);
		final PriceByCurrency priceBySecondCurrency = PriceByCurrencyFactory.buildPriceByCurrencyForVkA0(extraCurrency, alternateCurrencyPriceInfo);
		final PriceByUnitOfPrice priceByUnitOfPrice = PriceByUnitOfPriceFactory.buildPriceByUnitOfPrice(UNIT_OF_PRICE, IS_ACTIVE_PRICE, priceByCurrency, priceBySecondCurrency);
		return buildPriceHierarchy(hierarchyType, PriceEnums.Level.STORE, priceByUnitOfPrice);
	}

}

package com.marksandspencer.price.factory;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListing;
import org.springframework.data.domain.PageImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PriceFactory {

	static final String DEFAULT_PRICE_ID = "123400";

	private static final String NODE_ID_STORE = "1234";

	private static final String DATE_FORMAT = "dd/M/yyyy";

	/**
	 * Create a mock list of prices.
	 *
	 * @return list of mocked prices
	 */
	public static PageImpl<PriceListing> getPriceList() {

		final List<PriceListing> priceListings = new ArrayList<>();

		final PriceListing list_one = new PriceListing();
		list_one.setProductId("1234");

		final PriceListing list_two = new PriceListing();
		list_two.setProductId("5678");

		priceListings.add(list_one);
		priceListings.add(list_two);

		final PageImpl<PriceListing> pagePriceListings;
		pagePriceListings = new PageImpl<>(priceListings);

		return pagePriceListings;
	}

	/**
	 * Default Price.
	 *
	 * @return default mock price object
	 */
	public static Price getPrice() {
		return PriceFactory.getPrice(DEFAULT_PRICE_ID);
	}

	/**
	 * The fields of Price with mock data added in.
	 *
	 * @return mocked price object
	 */
	public static Price getPrice(final String priceId) {
		final Price price = getBasicPrice(priceId);

		final AdminPrice adminPrice = getAdminPrice();
		price.setAdminPrice(adminPrice);

		return price;
	}

	public static Price getPriceWithMultipleCurrencies() {
		return PriceFactory.getPriceWithMultipleCurrencies(DEFAULT_PRICE_ID);
	}

	public static Price getPriceWithMultipleCurrencies(final String priceId) {
		final Price price = getBasicPriceWithMultipleCurrencies(priceId);

		final AdminPrice adminPrice = getAdminPrice();
		price.setAdminPrice(adminPrice);

		return price;
	}

	public static Price getPriceWithMultipleUnitOfPrices() {
		return PriceFactory.getPriceWithMultipleUnitOfPrices(DEFAULT_PRICE_ID);
	}

	public static Price getPriceWithMultipleUnitOfPrices(final String priceId) {
		final Price price = getBasicPriceWithMultipleUnitOfPrices(priceId);

		final AdminPrice adminPrice = getAdminPrice();
		price.setAdminPrice(adminPrice);

		return price;
	}

	public static Price getStorePrice(final String productId, String store_node_id) {

		List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();
		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.STORE, store_node_id);

		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);

		final Price price = new Price();
		price.setProductId(productId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	public static Price getStorePrice(final String productId) {
		return getStorePrice(productId, NODE_ID_STORE);
	}

	public static Price getOrganisationPrice(final String productId) {

		List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();
		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.ORGANISATION, Constant.ORGANISATION_ID_DEFAULT);
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);

		final Price price = new Price();
		price.setProductId(productId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	public static Price getStorePriceWithMultipleCurrencies(final String productId, PriceEnums.Level level, String store_node_id) {
		List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(level, store_node_id);
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);

		final Price price = new Price();
		price.setProductId(productId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	public static Price getBasicPrice() {
		return PriceFactory.getBasicPrice(DEFAULT_PRICE_ID);
	}

	public static Price getBasicPrice(final String priceId) {

		List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
		priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);
		priceHierarchies.add(priceHierarchy1);


		final Price price = new Price();
		price.setProductId(priceId);
		price.setPriceHierarchies(priceHierarchies);

		return price;
	}

	public static Price getBasicPriceWithMultipleCurrencies() {
		return PriceFactory.getBasicPriceWithMultipleCurrencies(DEFAULT_PRICE_ID);
	}

	public static Price getBasicPriceWithMultipleCurrencies(final String priceId) {

		List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceWithMultipleCurrencies();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
		priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);
		priceHierarchies.add(priceHierarchy1);


		final Price price = new Price();
		price.setProductId(priceId);
		price.setPriceHierarchies(priceHierarchies);

		return price;
	}

	public static Price getBasicPriceWithMultipleUnitOfPrices(final String priceId) {

		List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceWithMultipleUnitOfPrices();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
		priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);
		priceHierarchies.add(priceHierarchy1);


		final Price price = new Price();
		price.setProductId(priceId);
		price.setPriceHierarchies(priceHierarchies);

		return price;
	}


	public static List<PriceInfo> createPriceInfo() {
		final PriceInfo priceInfo = new PriceInfo();
		List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setAmount("10000");
		priceByCurrency.setCurrency(Constant.CURRENCY_EUR);
		priceByCurrency.setUnitQty(1);
		priceByCurrencies.add(priceByCurrency);
		priceInfo.setPriceByCurrency(priceByCurrencies);

		priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
		priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);

		final PriceInfo priceInfo2 = new PriceInfo();
		List<PriceByCurrency> priceByCurrencies2 = new ArrayList<>();
		final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
		priceByCurrency2.setAmount("10030");
		priceByCurrency2.setCurrency(Constant.CURRENCY_EUR);
		priceByCurrency2.setUnitQty(1);
		priceByCurrencies2.add(priceByCurrency2);
		priceInfo2.setPriceByCurrency(priceByCurrencies2);

		priceInfo2.setValidFrom(LocalDate.parse("2017-05-08"));
		priceInfo2.setValidTo(LocalDate.parse("2020-05-08"));
		priceInfo2.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo2.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);

		final ArrayList<PriceInfo> priceInfoList = new ArrayList<PriceInfo>();
		priceInfoList.add(priceInfo);
		priceInfoList.add(priceInfo2);

		return priceInfoList;
	}

	public static List<PriceInfo> createPriceInfoWithMultipleCurrencies() {
		final PriceInfo priceInfo = new PriceInfo();
		List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setAmount("10000");
		priceByCurrency.setCurrency(Constant.CURRENCY_GBP);
		priceByCurrency.setUnitQty(1);
		priceByCurrencies.add(priceByCurrency);

		final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
		priceByCurrency2.setAmount("10030");
		priceByCurrency2.setCurrency(Constant.CURRENCY_EUR);
		priceByCurrency2.setUnitQty(1);
		priceByCurrencies.add(priceByCurrency2);
		priceInfo.setPriceByCurrency(priceByCurrencies);

		priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
		priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);
		final ArrayList<PriceInfo> priceInfoList = new ArrayList<PriceInfo>();
		priceInfoList.add(priceInfo);

		return priceInfoList;
	}

	public static PriceHierarchy createPriceHierarchy(PriceEnums.Level level, String nodeId) {
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setLevel(level);
		priceHierarchy.setNodeId(nodeId);
		return priceHierarchy;
	}

	public static List<PriceByUnitOfPrice> createPriceByUnitOfPriceForSingleCurrency() {
		List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
		PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
		List<PriceInfo> priceInfoList = createPriceInfo();
		priceByUnitOfPrice.setPriceInfoList(priceInfoList);
		priceByUnitOfPriceList.add(priceByUnitOfPrice);
		return priceByUnitOfPriceList;
	}

	public static List<PriceByUnitOfPrice> createPriceByUnitOfPriceWithMultipleCurrencies() {
		List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
		PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
		List<PriceInfo> priceInfoList = createPriceInfoWithMultipleCurrencies();
		priceByUnitOfPrice.setPriceInfoList(priceInfoList);
		priceByUnitOfPriceList.add(priceByUnitOfPrice);
		return priceByUnitOfPriceList;
	}

	public static List<PriceByUnitOfPrice> createPriceWithMultipleUnitOfPrices() {
		List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
		PriceByUnitOfPrice priceByUnitOfPrice1 = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
		List<PriceInfo> priceInfoList = createPriceInfo();
		priceByUnitOfPrice1.setPriceInfoList(priceInfoList);
		priceByUnitOfPriceList.add(priceByUnitOfPrice1);

		PriceByUnitOfPrice priceByUnitOfPrice2 = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false);
		priceByUnitOfPrice2.setPriceInfoList(priceInfoList);
		priceByUnitOfPriceList.add(priceByUnitOfPrice2);

		return priceByUnitOfPriceList;
	}

	private static PriceByUnitOfPrice createPriceByUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice, boolean active) {
		final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
		priceByUnitOfPrice.setActive(active);
		priceByUnitOfPrice.setUnitOfPrice(unitOfPrice);
		return priceByUnitOfPrice;
	}

	public static AdminPrice getAdminPrice() {
		final AdminPrice adminPrice = new AdminPrice();
		adminPrice.setLabelType("J");
		return adminPrice;
	}
}

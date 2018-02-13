package com.marksandspencer.price.factory;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListing;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PriceFactory {

	static final String DEFAULT_PRICE_ID = "123400";

    private static final String DATE_FORMAT = "dd/M/yyyy";

	/**
	 * Create a mock list of prices.
	 * @return list of mocked prices
	 */
	public static PageImpl<PriceListing> getPriceList() {

		final List<PriceListing> priceListings  = new ArrayList<>();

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
	 * @return default mock price object
	 */
	public static Price getPrice() {
		return PriceFactory.getPrice(DEFAULT_PRICE_ID);
	}

	/**
	 * The fields of Price with mock data added in.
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

	public static Price getStorePrice(final String productId, PriceEnums.Level level, String store_node_id) {
		List<PriceInfo> priceInfoList =  createPriceInfo();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(level, store_node_id);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);

		final Price price = new Price();
		price.setProductId(productId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	public static Price getStorePriceWithMultipleCurrencies(final String productId, PriceEnums.Level level, String store_node_id) {
		List<PriceInfo> priceInfoList =  createPriceInfoWithMultipleCurrencies();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(level, store_node_id);
		priceHierarchy.setPriceInfoList(priceInfoList);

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
		List<PriceInfo> priceInfoList =  createPriceInfo();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, "05");
		priceHierarchy.setPriceInfoList(priceInfoList);

		final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, "1000");
		priceHierarchy1.setPriceInfoList(priceInfoList);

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
		List<PriceInfo> priceInfoList =  createPriceInfoWithMultipleCurrencies();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, "05");
		priceHierarchy.setPriceInfoList(priceInfoList);

		final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, "1000");
		priceHierarchy1.setPriceInfoList(priceInfoList);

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
		priceByCurrency.setCurrency("Euro");
		priceByCurrency.setUnitQty(1);
		priceByCurrencies.add(priceByCurrency);
		priceInfo.setPriceByCurrency(priceByCurrencies);

		priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
		priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);

		final PriceInfo priceInfo2 = new PriceInfo();
		List<PriceByCurrency> priceByCurrencies2 = new ArrayList<>();
		final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
		priceByCurrency2.setAmount("10030");
		priceByCurrency2.setCurrency("Euro");
		priceByCurrency2.setUnitQty(1);
		priceByCurrencies2.add(priceByCurrency2);
		priceInfo2.setPriceByCurrency(priceByCurrencies2);

		priceInfo2.setValidFrom(LocalDate.parse("2017-05-08"));
		priceInfo2.setValidTo(LocalDate.parse("2020-05-08"));
		priceInfo2.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo2.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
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
		priceByCurrency.setCurrency("GBP");
		priceByCurrency.setUnitQty(1);
		priceByCurrencies.add(priceByCurrency);

		final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
		priceByCurrency2.setAmount("10030");
		priceByCurrency2.setCurrency("Euro");
		priceByCurrency2.setUnitQty(1);
		priceByCurrencies.add(priceByCurrency2);
		priceInfo.setPriceByCurrency(priceByCurrencies);

		priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
		priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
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

	public static Price createPrice(final PriceForm priceForm) {
        final Price price = new Price();
        if (StringUtils.isNotEmpty(priceForm.getProductId())) {
            price.setProductId(priceForm.getProductId());
        } else {
            price.setProductId("ID : " + UUID.randomUUID());
        }

        final PriceInfo priceInfo = new PriceInfo();
		List<PriceByCurrency> priceByCurrencies = new ArrayList<>();
		final PriceByCurrency priceByCurrency = new PriceByCurrency();
		priceByCurrency.setAmount("10090");
		priceByCurrency.setCurrency("Euro");
		priceByCurrency.setUnitQty(1);
		priceByCurrencies.add(priceByCurrency);
		priceInfo.setPriceByCurrency(priceByCurrencies);

		priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);

        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId("105");
		priceHierarchy.setLevel(PriceEnums.Level.PRICELIST);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);

        price.setPriceHierarchies(priceHierarchies);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

		return price;
	}

	public static AdminPrice getAdminPrice() {
		final AdminPrice adminPrice = new AdminPrice();
		adminPrice.setLabelType("J");
		return adminPrice;
	}
}

package com.marksandspencer.price.factory;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.Price;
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

	public static Price getOrganisationPrice(final String productId) {
		List<PriceInfo> priceInfoList =  createPriceInfo();

		final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.ORGANISATION, Constant.ORGANISATION_ID_DEFAULT);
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

	public static List<PriceInfo> createPriceInfo() {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setAmount("10000");
		priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
		priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setCurrency("Euro");
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setUnitQty(1);
		priceInfo.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
		priceInfo.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);

		final PriceInfo priceInfo2 = new PriceInfo();
		priceInfo2.setAmount("10030");
		priceInfo2.setValidFrom(LocalDate.parse("2017-05-08"));
		priceInfo2.setValidTo(LocalDate.parse("2020-05-08"));
		priceInfo2.setCurrency("Euro");
		priceInfo2.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo2.setUnitQty(1);
		priceInfo2.setUnitOfPrice(PriceEnums.UnitOfPrice.EA);
		priceInfo2.setConditionTypeSap(PriceEnums.ConditionTypeSap.VKP0);

		final ArrayList<PriceInfo> priceInfoList = new ArrayList<PriceInfo>();
		priceInfoList.add(priceInfo);
		priceInfoList.add(priceInfo2);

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
        priceInfo.setAmount("10090");
        priceInfo.setValidFrom(LocalDate.parse("2017-04-08"));
        priceInfo.setValidTo(LocalDate.parse("2017-05-08"));
		priceInfo.setCurrency("Euro");
		priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
		priceInfo.setUnitQty(1);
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

package com.marksandspencer.price.factory;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.domain.PriceInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageImpl;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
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
        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setValidFrom(getFormattedDate());
        priceInfo.setValidTo(getFormattedDate());
        priceInfo.setCurrency("Euro");
        priceInfo.setPriceTypeIndicator("priceTypeIndicator");

        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);

        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setHierarchyType(PriceHierarchy.HierarchyType.OUTLET);
        priceHierarchy.setPriceInfoList(priceInfoList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

	    final Price price = new Price();
        price.setProductId(priceId);
        price.setPriceHierarchies(priceHierarchies);
		return price;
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
        priceInfo.setValidFrom(getFormattedDate());
        priceInfo.setValidTo(getFormattedDate());
		priceInfo.setCurrency("Euro");
		priceInfo.setPriceTypeIndicator("priceTypeIndicator");
        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setHierarchyType(PriceHierarchy.HierarchyType.OUTLET);
		priceHierarchy.setPriceInfoList(priceInfoList);

		final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
		priceHierarchies.add(priceHierarchy);

        price.setPriceHierarchies(priceHierarchies);
		return price;
	}

    public static String getFormattedDate() {
        final Date date = Date.from(Instant.now());
        final SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT);
        return formatter.format(date);
    }

	public static AdminPrice getAdminPrice() {
		final AdminPrice adminPrice = new AdminPrice();
		adminPrice.setProductId("87654321");
		adminPrice.setLabelType("J");
		return adminPrice;
	}
}

package com.marksandspencer.price.factory;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.domain.PriceListing;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PriceFactory {

	static final String DEFAULT_PRODUCT_ID = "1234";
	/**
	 * Create a mock list of prices.
	 * @return list of mocked prices
	 */
	public static PageImpl<PriceListing> getPriceList() {

		final List<PriceListing> priceListings  = new ArrayList<>();

		final PriceListing list_one = new PriceListing();
		list_one.setPriceId("1234");
		list_one.setPriceDescription("Cost price");
		list_one.setPriceType("price type");

		final PriceListing list_two = new PriceListing();
		list_one.setPriceId("5678");
		list_one.setPriceDescription("Cost price 2");
		list_one.setPriceType("price type 2");

        priceListings.add(list_one);
        priceListings.add(list_two);

		final PageImpl<PriceListing> pagePriceListings;
        pagePriceListings = new PageImpl<>(priceListings);

		return pagePriceListings;
	}

	public static List<Price> getPricesList() {
		final List list = new ArrayList();
		list.add(PriceFactory.getPrice(DEFAULT_PRODUCT_ID));
		list.add(PriceFactory.getPrice("5678"));
		return list;
	}

	public static PageImpl<Price> getPagePricesList() {
		final List list = new ArrayList();
		list.add(PriceFactory.getPrice(DEFAULT_PRODUCT_ID));
		list.add(PriceFactory.getPrice("5678"));
		return new PageImpl<>(list);
	}

	/**
	 * Default Price.
	 * @return default mock product object
	 */
	public static Price getPrice() {
		return PriceFactory.getPrice(DEFAULT_PRODUCT_ID);
	}

	/**
	 * The fields of Price with mock data added in.
	 * @return mocked price object
	 */

	public static Price getPrice(final String priceId) {
	    Price price = new Price();
        price.setPricetId(priceId);
	    price.setPriceType("price-type");
	    price.setPriceDescription("price description");
		return price;
	}

	public static Price createPrice(final PriceForm priceForm) {
        Price price = new Price();
        if (StringUtils.isNotEmpty(priceForm.getPriceId())) {
            price.setPricetId(priceForm.getPriceId());
        } else {
            price.setPricetId("ID : " + UUID.randomUUID());
        }
        price.setPriceType(priceForm.getPriceType());
        price.setPriceDescription(priceForm.getPriceDescription());
		return price;
	}
}

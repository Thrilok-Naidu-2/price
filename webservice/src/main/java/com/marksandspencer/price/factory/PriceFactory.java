package com.marksandspencer.price.factory;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceHierarchy;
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

    private static final String DATE_FORMAT = "yyyy-mm-dd";

	/**
	 * Create a mock list of prices.
	 * @return list of mocked prices
	 */
	public static PageImpl<PriceListing> getPriceList() {

		final List<PriceListing> priceListings  = new ArrayList<>();

		final PriceListing list_one = new PriceListing();
		list_one.setArticleNo("1234");
		list_one.setPriceDescription("Cost price");
		list_one.setPriceType("price type");

		final PriceListing list_two = new PriceListing();
		list_one.setArticleNo("5678");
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
		list.add(PriceFactory.getPrice(DEFAULT_PRICE_ID));
		list.add(PriceFactory.getPrice("5678"));
		return list;
	}

	public static PageImpl<Price> getPagePricesList() {
		final List list = new ArrayList();
		list.add(PriceFactory.getPrice(DEFAULT_PRICE_ID));
		list.add(PriceFactory.getPrice("5678"));
		return new PageImpl<>(list);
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
	    final Price price = new Price();
        price.setArticleNo(priceId);
	    price.setPriceType("price type");
	    price.setPriceDescription("price description");
	    price.setArticleNo(priceId);
	    price.setPriceHierarchy(PriceHierarchy.OUTLET);
	    price.setSiteNo("SiteNo");

        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10000");
        priceInfo.setValidFrom(getFormattedDate());
        priceInfo.setValidTo(getFormattedDate());
        priceInfo.setCurrency("Euro");
        priceInfo.setPriceTypeIndicator("priceTypeIndicator");
        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
	    price.setPriceInfoList(priceInfoList);
		return price;
	}

	public static Price createPrice(final PriceForm priceForm) {
        final Price price = new Price();
        if (StringUtils.isNotEmpty(priceForm.getArticleNo())) {
            price.setArticleNo(priceForm.getArticleNo());
        } else {
            price.setArticleNo("ID : " + UUID.randomUUID());
        }
        price.setPriceType(priceForm.getPriceType());
        price.setPriceDescription(priceForm.getPriceDescription());
        price.setPriceHierarchy(PriceHierarchy.OUTLET);
        price.setSiteNo("SiteNo");

        final PriceInfo priceInfo = new PriceInfo();
        priceInfo.setAmount("10090");
        priceInfo.setValidFrom(getFormattedDate());
        priceInfo.setValidTo(getFormattedDate());
		priceInfo.setCurrency("Euro");
		priceInfo.setPriceTypeIndicator("priceTypeIndicator");
        final ArrayList<PriceInfo> priceInfoList = new ArrayList();
        priceInfoList.add(priceInfo);
        price.setPriceInfoList(priceInfoList);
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

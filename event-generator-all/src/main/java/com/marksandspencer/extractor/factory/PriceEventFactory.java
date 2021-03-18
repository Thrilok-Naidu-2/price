package com.marksandspencer.extractor.factory;


import java.time.Instant;


import com.marksandspencer.extractor.domain.event.Price;
import com.marksandspencer.extractor.domain.event.PriceEvent;


public class PriceEventFactory {

	private static final String SOURCE_PATH = "/api/prices/v1";

	private static final String GET_PRODUCT_PATH = "/api/prices/v1/id/";

	private static final String CONTENT_TYPE = "application/json";

	private static final String IDOC = "0000001973169098";

	private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

	public static PriceEvent buildPriceEvent() {

//		Price price = PriceFactory.getDefaultProduct();
		PriceEvent.Data data = new PriceEvent.Data();
//		data.setPrice(price);
		PriceEvent priceEvent = new PriceEvent();
//		priceEvent.setData(data);
//		priceEvent.setDatacontenttype(CONTENT_TYPE);
//		priceEvent.setId(ID);
//		priceEvent.setIdoc(IDOC);
//		priceEvent.setSource(SOURCE_PATH);
//		priceEvent.setSpecversion("1.0");
//		priceEvent.setSubject(GET_PRODUCT_PATH + price.getProductId());
//		final Instant instant = Instant.parse("2021-01-08T19:32:41Z");
//		priceEvent.setTime(instant);
//		priceEvent.setType("enterpriseservices.price.all");
		return priceEvent;
	}
}
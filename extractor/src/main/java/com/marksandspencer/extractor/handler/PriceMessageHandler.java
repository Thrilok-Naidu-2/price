package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.I0020Message;
import com.marksandspencer.extractor.domain.Price;
import com.marksandspencer.extractor.parser.I0020Parser;
import com.marksandspencer.extractor.parser.PriceExtractor;
import com.marksandspencer.extractor.parser.PricePersister;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PriceMessageHandler {

	@Autowired
	private I0020Parser i0020Parser;

	@Autowired
	private PricePersister pricePersister;

	@Autowired
	private PriceExtractor priceExtractor;

	public void processMessage(final String xmlMessage) {
		final I0020Message i0020Message = i0020Parser.parse(xmlMessage);
		final List<Price> priceList = priceExtractor.parse(i0020Message);
		pricePersister.persistPrice(priceList);
		//pricePersister.persistPriceWith(priceList);
	}


}

package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.parser.GenericPriceParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class RetailPriceMessageHandler extends PriceMessageHandler {

	@Autowired
	@Qualifier("RetailPrice")
	private GenericPriceParser parser;

	protected GenericPriceParser getPriceParser() {
		return parser;
	}

}

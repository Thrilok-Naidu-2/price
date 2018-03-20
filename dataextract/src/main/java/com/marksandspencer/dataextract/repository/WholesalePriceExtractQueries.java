package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.WholesalePrice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WholesalePriceExtractQueries implements DataExtractQueries<WholesalePrice> {

	private final WholesalePriceRepository wholesalePriceRepository;

	@Autowired
	public WholesalePriceExtractQueries(final WholesalePriceRepository wholesalePriceRepository) {
		this.wholesalePriceRepository = wholesalePriceRepository;
	}

	@Override
	public long count() {
		return 0;
	}
}

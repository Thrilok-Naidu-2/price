package com.marksandspencer.extractor.service;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PriceServiceImpl {

	@Autowired
	private final PriceRepository priceRepository;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());


	public PriceServiceImpl(PriceRepository priceRepository) {
		this.priceRepository = priceRepository;
	}


	public Price getPrice(final String productId) {
		Price price = priceRepository.findByProductId(productId);

		return price;
	}

	public Price savePrice(final Price price) {
		priceRepository.save(price);
		return price;
	}


}
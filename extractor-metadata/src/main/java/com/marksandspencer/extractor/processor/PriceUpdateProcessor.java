package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.persistence.PriceMetadata;
import com.marksandspencer.extractor.repository.PriceDataIntegrityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;



@Component
public class PriceUpdateProcessor {

	@Autowired
	private PriceDataIntegrityRepository priceDataIntegrityRepository;

	public void saveMetadata(PriceMetadata priceMetadata) {
		PriceMetadata existingPriceMetadata = priceDataIntegrityRepository.findByIdocNumber(priceMetadata.getIdocNumber());
		if (null != existingPriceMetadata) {
			existingPriceMetadata.getAssortmentList().addAll(priceMetadata.getAssortmentList());
			priceDataIntegrityRepository.save(existingPriceMetadata);
		} else {
			priceDataIntegrityRepository.save(priceMetadata);
		}
	}

}

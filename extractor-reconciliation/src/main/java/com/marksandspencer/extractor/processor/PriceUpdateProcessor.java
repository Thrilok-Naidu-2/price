package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.persistence.PriceReconciliationData;
import com.marksandspencer.extractor.repository.PriceDataIntegrityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;



@Component
public class PriceUpdateProcessor {

    @Autowired
    private PriceDataIntegrityRepository priceDataIntegrityRepository;

    public void saveReconciliationData(PriceReconciliationData priceReconciliationData) {
        priceDataIntegrityRepository.save(priceReconciliationData);

    }

}

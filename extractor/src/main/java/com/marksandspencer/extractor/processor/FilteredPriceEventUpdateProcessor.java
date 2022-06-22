package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import com.marksandspencer.extractor.repository.impl.FilteredPriceEventsRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class FilteredPriceEventUpdateProcessor {

	@Autowired
	private FilteredPriceEventsRepositoryImpl filteredPriceEventsRepositoryImpl;

	public void saveFilteredPriceEventsData(FilteredPriceEvents filteredPriceEvents) {
		filteredPriceEventsRepositoryImpl.updateAssortmentList(filteredPriceEvents);

	}

}

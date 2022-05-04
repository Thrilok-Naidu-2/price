package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.persistence.FilteredPriceEvents;
import com.marksandspencer.extractor.repository.FilteredPriceEventsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class FilteredPriceEventUpdateProcessor {

	@Autowired
	private FilteredPriceEventsRepository filteredPriceEventsRepository;

	public void saveFilteredPriceEventsData(FilteredPriceEvents filteredPriceEvents) {
		filteredPriceEventsRepository.save(filteredPriceEvents);

	}

}

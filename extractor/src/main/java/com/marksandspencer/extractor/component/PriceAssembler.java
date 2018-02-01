package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PriceAssembler {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceHelper priceHelper;

	public Price returnPriceWithValidDatesArrangedinSequence(final Price newPrice) {
		List<PriceInfo> newPriceInfo = getPriceInfo(newPrice);
		List<PriceInfo> updatedPriceInfo = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfo, newPrice.getCreatedTimeStamp());
		Price updatedPrice = createPrice(newPrice, updatedPriceInfo);
		return updatedPrice;
	}

	public Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final Price existingPrice) {
		List<PriceInfo> newPriceInfo = getPriceInfo(newPrice);
		List<PriceInfo> existingPriceInfo = getPriceInfo(existingPrice);
		List<PriceInfo> updatePriceInfo = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);
		Price updatedPrice = createPrice(newPrice, updatePriceInfo);
		return updatedPrice;
	}

	private List<PriceInfo> getPriceInfo(final Price price) {
		return isEmptyPrice(price) ? Collections.emptyList() : price.getPriceHierarchies().get(0).getPriceInfoList();
	}

	private boolean isEmptyPrice(final Price price) {
		final List<PriceHierarchy> priceHierarchyList = price.getPriceHierarchies();
		return ObjectUtils.isEmpty(priceHierarchyList) || ObjectUtils.isEmpty(priceHierarchyList.get(0).getPriceInfoList());
	}

	private Price createPrice(final Price newPrice, List<PriceInfo> updatedPriceInfo) {
		Price price = new Price();
		price.setCreatedTimeStamp(newPrice.getCreatedTimeStamp());
		price.setProductId(newPrice.getProductId());
		price.setPriceHierarchies(createPriceHierarchy(updatedPriceInfo, newPrice.getPriceHierarchies().get(0)));
		return price;
	}

	private List<PriceHierarchy> createPriceHierarchy(List<PriceInfo> updatedPriceInfo, final PriceHierarchy newPriceHierarchy) {
		List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
		priceHierarchy.setLevel(newPriceHierarchy.getLevel());
		priceHierarchy.setPriceInfoList(updatedPriceInfo);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}
	
}

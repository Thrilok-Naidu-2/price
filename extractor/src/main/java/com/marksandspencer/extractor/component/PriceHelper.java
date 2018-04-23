package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceHelper {

	@Autowired
	private PriceRepository priceRepository;


	public List<PriceInfo> arrangeDatesInSequence(final List<PriceInfo> priceInfoList) {
		List<PriceInfo> updatedPriceinfo = new ArrayList<>();
		LocalDate tempValidFrom = null;
		LocalDate tempValidTo = null;
		for (PriceInfo priceInfo : priceInfoList) {
			if (priceInfo.getConditionType() == PriceEnums.ConditionType.TPR) {
				tempValidFrom = priceInfo.getValidFrom();
				tempValidTo = priceInfo.getValidTo();
			} else {
				if (tempValidFrom != null & tempValidTo != null) {
					if (priceInfo.getValidFrom().isBefore(tempValidTo)) {
						priceInfo.setValidFrom(tempValidTo.plus(1, ChronoUnit.DAYS));
					}
				}
			}
			updatedPriceinfo.add(priceInfo);
		}
		return updatedPriceinfo;
	}

	public List<PriceInfo> splitAndMergeDates(final List<PriceInfo> existingPricePriceInfoList, final List<PriceInfo> newPriceInfoList) {
		List<PriceInfo> updatedPriceInfo = new ArrayList<>();
		updatedPriceInfo.addAll(newPriceInfoList);
		boolean status = true;

		final PriceInfo newPriceInfo = newPriceInfoList.get(0);
		for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
			boolean addExisting = true;
			if (isDateMatchingDate(newPriceInfo, existingPriceInfo))  break;
			if (status) {
				if (checkNewPriceStartDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
					existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
					status = false;
				}
				else if (checkExistingPriceStartDateIsBetweenNewPriceDate(newPriceInfo, existingPriceInfo)) {
					addExisting = false;
				}
				if(addExisting) {
					updatedPriceInfo.add(existingPriceInfo);
				}
			}
		}
		Collections.sort(updatedPriceInfo, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		return updatedPriceInfo;
	}


	public List<PriceHierarchy> filterByNodeId(final Price price, final String nodeId) {
		return price.getPriceHierarchies().stream().filter(t -> t.getNodeId().equalsIgnoreCase(nodeId)).collect(Collectors.toList());
	}

	public List<PriceHierarchy> filterExistingPriceByNodeId(final Price existingPrice, final Price newPrice) {
		String nodeId = newPrice.getPriceHierarchies().get(0).getNodeId();
		return filterByNodeId(existingPrice, nodeId);
	}

	public boolean checkPriceIsLatest(final Price newPrice, final Price existingPrice) {
		final String newNodeId = newPrice.getPriceHierarchies().get(0).getNodeId();

		if (existingPrice == null || existingPrice.getPriceHierarchies().stream().noneMatch(priceHierarchy -> priceHierarchy.getNodeId().equals(newNodeId))) {
			return true;
		}
		return newPrice.getCreatedTimeStamp().isAfter(existingPrice.getCreatedTimeStamp());
	}

	private boolean isDateMatchingDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return newPriceInfo.getValidFrom().isEqual(existingPriceInfo.getValidFrom());
	}

	private boolean checkNewPriceStartDateIsBetweenExistingPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo()));
	}

	private boolean checkExistingPriceStartDateIsBetweenNewPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidTo().isAfter(existingPriceInfo.getValidFrom()));
	}

}

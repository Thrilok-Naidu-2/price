package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.helper.date.DateUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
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

	private Instant createdTimestamp;

	public void setCreatedTimestamp(Instant createdTimestamp) {
		this.createdTimestamp = createdTimestamp;
	}

	public List<PriceInfo> arrangeDatesInSequence(final List<PriceInfo> priceInfoList) {
		List<PriceInfo> updatedPriceinfo = new ArrayList<>();
		LocalDate tempValidFrom = null;
		LocalDate tempValidTo = null;
		for (PriceInfo priceInfo : priceInfoList) {
			if (priceInfo.getPriceTypeCondition().equalsIgnoreCase(Constant.TPR)) {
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

	public List<PriceInfo> splitAndMergeDates(List<PriceInfo> existingPricePriceInfoList, List<PriceInfo> newPriceInfoList) {
		List<PriceInfo> updatedPriceInfo = new ArrayList<>();
		updatedPriceInfo.addAll(newPriceInfoList);
		boolean status = true;
		final PriceInfo newPriceInfo = newPriceInfoList.get(0);
		for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
			if (isDateMatchingOrBeforeDate(newPriceInfo, existingPriceInfo))  break;
			if (isProductPriceFutureDated(newPriceInfo, existingPriceInfo)) break;
			if (status) {
			//	if (isPriceValidForCurrentTimestamp(newPriceInfo)) {
					if (checkNewPriceStartDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
						existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
						status = false;
					}
					updatedPriceInfo.add(existingPriceInfo);
			//	}
			}
		}
		Collections.sort(updatedPriceInfo, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		return updatedPriceInfo;
	}

	private boolean isPriceValidForCurrentTimestamp(PriceInfo newPriceInfo) {
		boolean isPriceValidForCurrentTimestamp;
		Instant validFrom = DateUtils.parseLocalDateToInstant(newPriceInfo.getValidFrom());
		Instant validTo = DateUtils.parseLocalDateToInstant(newPriceInfo.getValidTo());
		if (validFrom.isAfter(createdTimestamp)) {
			isPriceValidForCurrentTimestamp = false;
		}  else {
			isPriceValidForCurrentTimestamp =  (validFrom.isBefore(createdTimestamp) && validTo.isAfter(createdTimestamp));
		}
		return isPriceValidForCurrentTimestamp;
	}

	private boolean isDateMatchingOrBeforeDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return newPriceInfo.getValidFrom().compareTo(existingPriceInfo.getValidFrom()) <=  0;
	}

	private boolean checkNewPriceStartDateIsBetweenExistingPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo()));
	}

	public List<PriceHierarchy> filterByHierarchyType(final Price price, final String hierarchyType) {
		return price.getPriceHierarchies().stream().filter(t -> t.getHierarchyType().equalsIgnoreCase(hierarchyType)).collect(Collectors.toList());
	}

	public boolean checkPriceIsLatest(final Price newPrice) {
		final Price existingPrice = priceRepository.findByProductIdAndHierarchyType(newPrice.getProductId(), newPrice.getPriceHierarchies().get(0).getHierarchyType());
		if (existingPrice == null) {
			return true;
		}
		return DateUtils.comapareTimestamp(existingPrice.getCreatedTimeStamp(), newPrice.getCreatedTimeStamp());
	}

	private boolean isProductPriceFutureDated(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		Instant newValidFrom = DateUtils.parseLocalDateToInstant(newPriceInfo.getValidFrom());
		Instant existingValidFrom = DateUtils.parseLocalDateToInstant(existingPriceInfo.getValidFrom());
		return (newValidFrom.isBefore(createdTimestamp) && existingValidFrom.isAfter(createdTimestamp));

		//return (checkDateIsAfterGivenDate(newPriceInfo.getValidFrom()) && checkDateIsAfterGivenDate(existingPriceInfo.getValidFrom()));
	}

	private boolean checkDateIsAfterGivenDate(LocalDate date) {
		return date.isAfter(LocalDate.now());
	}

}

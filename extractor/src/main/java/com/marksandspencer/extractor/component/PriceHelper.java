package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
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
			if (status) {
				if (!checkDatesAreEqual(existingPriceInfo.getValidFrom(), newPriceInfo.getValidFrom()) && checkDatesAreEqual(existingPriceInfo.getValidTo(), newPriceInfo.getValidTo())) {
					if (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo())) {
						existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
						status = false;
					}
					updatedPriceInfo.add(existingPriceInfo);
				}
			}
		}
		Collections.sort(updatedPriceInfo, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		return updatedPriceInfo;
	}

	//to clarify some scenarios with steve
	public boolean isPriceFutureDated(List<PriceInfo> existingPricePriceInfoList, List<PriceInfo> newPriceInfoList) {
		boolean newprice = false;
		boolean existingPrice = false;
		final PriceInfo newPriceInfo = newPriceInfoList.get(0);
		if (newPriceInfo.getValidFrom().isAfter(LocalDate.now())) {
			newprice = true;
		}

		final PriceInfo existingPriceInfo = existingPricePriceInfoList.get(0);
		if (existingPriceInfo.getValidFrom().isAfter(LocalDate.now())) {
			existingPrice = true;
		}

		return (newprice && existingPrice);

	}

	private List<PriceInfo> validateDatesForPriceInfo(PriceInfo existingPriceInfo, PriceInfo newPriceInfo) {
		List<PriceInfo> updatedPriceInfo = new ArrayList<>();
		boolean status = true;
		if (status) {
			if (!checkDatesAreEqual(existingPriceInfo.getValidFrom(), newPriceInfo.getValidFrom()) && checkDatesAreEqual(existingPriceInfo.getValidTo(), newPriceInfo.getValidTo())) {
				if (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo())) {
					existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
					status = false;
				}
			}
			updatedPriceInfo.add(existingPriceInfo);
		}
		return updatedPriceInfo;

	}

	private boolean checkDatesAreEqual(LocalDate existingDate, LocalDate newDate) {
		if (newDate.compareTo(existingDate) == 0) {
			return true;
		}
		return false;
	}

	public List<PriceHierarchy> filterByHierarchyType(final Price price, final String hierarchyType) {
		return price.getPriceHierarchies().stream().filter(t -> t.getHierarchyType().equalsIgnoreCase(hierarchyType)).collect(Collectors.toList());
	}

	public boolean checkPriceIsLatest(final Price newPrice, final Price existingPrice) {
		if (existingPrice == null) {
			return true;
		}
		return timestampComparison(existingPrice.getCreatedTimeStamp(), newPrice.getCreatedTimeStamp());
	}

	private boolean timestampComparison(Instant currentTimestamp, Instant newTimestamp) {
		return currentTimestamp == null || (newTimestamp != null && newTimestamp.isAfter(currentTimestamp));
	}


}

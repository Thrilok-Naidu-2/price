package com.marksandspencer.extractor.component;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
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

	public List<PriceByCurrency> arrangePriceByCurrencyDatesInSequence(final List<PriceByCurrency> priceByCurrencyList) {
		final List<PriceByCurrency> updatedPriceByCurrencyList = priceByCurrencyList
				.stream()
				.map(priceByCurrency -> arrangePriceByCurrencyDatesInSequence(priceByCurrency))
				.collect(Collectors.toList());
		return updatedPriceByCurrencyList;
	}

	public PriceByCurrency arrangePriceByCurrencyDatesInSequence(final PriceByCurrency priceByCurrency) {
		final PriceByCurrency updatedPriceByCurrency = new PriceByCurrency();
		updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
		final List<PriceInfo> updatedPriceInfoList = arrangeDatesInSequence(priceByCurrency.getPriceInfoList());
		updatedPriceByCurrency.setPriceInfoList(updatedPriceInfoList);
		return updatedPriceByCurrency;
	}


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

	public List<PriceByCurrency> splitAndMergePriceByCurrencyDates(final List<PriceByCurrency> existingPriceByCurrencyList, final List<PriceByCurrency> newPriceByCurrencyList) {
		final List<PriceByCurrency> updatedPriceByCurrencyList = new ArrayList<>();
		for (final PriceByCurrency existingPriceByCurrency : existingPriceByCurrencyList) {
			final PriceByCurrency newPriceByCurrency = newPriceByCurrencyList.stream().filter(priceByCurrency -> priceByCurrency.getCurrency().equals(existingPriceByCurrency.getCurrency())).findFirst().orElse(null);
			if (newPriceByCurrency != null) {
				final List<PriceInfo> updatedDates = splitAndMergeDates(existingPriceByCurrency.getPriceInfoList(), newPriceByCurrency.getPriceInfoList());
				newPriceByCurrency.setPriceInfoList(updatedDates);
				updatedPriceByCurrencyList.add(newPriceByCurrency);
			} else {
				updatedPriceByCurrencyList.add(existingPriceByCurrency);
			}
		}
		return updatedPriceByCurrencyList;
	}

	public List<PriceInfo> splitAndMergeDates(final List<PriceInfo> existingPricePriceInfoList, final List<PriceInfo> newPriceInfoList) {
		List<PriceInfo> updatedPriceInfo = new ArrayList<>();
		updatedPriceInfo.addAll(newPriceInfoList);
		boolean status = true;

		final PriceInfo newPriceInfo = newPriceInfoList.get(0);
		for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
			boolean addExisting = true;
			if (isDateMatchingDate(newPriceInfo, existingPriceInfo)) {
				break;
			}
			if (status) {
				if (checkNewPriceStartDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
					existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
					//status = false;
				} else if (checkExistingPriceStartDateIsBetweenNewPriceDate(newPriceInfo, existingPriceInfo)) {
					if (checkExistingPriceEndDateIsBeforeNewPriceEndDate(newPriceInfo, existingPriceInfo)) {
						existingPriceInfo.setValidFrom(newPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS));
						addExisting = true;
					} else {
						addExisting = false;
					}
				}
				if (addExisting) {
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

	private boolean checkExistingPriceEndDateIsBeforeNewPriceEndDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidTo().isBefore(existingPriceInfo.getValidTo()));
	}

}

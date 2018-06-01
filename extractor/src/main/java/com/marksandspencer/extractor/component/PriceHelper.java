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

	@Autowired
	private PriceArranger priceArranger;

	private static final LocalDate END_OF_TIME = LocalDate.parse("9999-12-31");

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
		final List<PriceInfo> updatedVkpoPriceInfoList = arrangeDatesInSequence(priceByCurrency.getVkp0PriceInfoList());
		final List<PriceInfo> updatedVkaoPriceInfoList = arrangeDatesInSequence(priceByCurrency.getVka0PriceInfoList());
		updatedPriceByCurrency.setVkp0PriceInfoList(updatedVkpoPriceInfoList);
		updatedPriceByCurrency.setVka0PriceInfoList(updatedVkaoPriceInfoList);
		return updatedPriceByCurrency;
	}


	public List<PriceInfo> mergePriceInfo(final List<PriceInfo> vkp0PriceInfoList, final List<PriceInfo> vka0PriceInfoList) {
		List<PriceInfo> tempVkp0List = new ArrayList<>(vkp0PriceInfoList);
		List<PriceInfo> tempVka0List = new ArrayList<>(vka0PriceInfoList);
		List<PriceInfo> updatedMergedPriceInfoList = new ArrayList<>();
		List<PriceInfo> pastDatesList = new ArrayList<>();
		for (PriceInfo vkp0priceInfo : tempVkp0List) {
			if (!updatedMergedPriceInfoList.isEmpty()) {
				List<PriceInfo> tempMergedList = new ArrayList<>(updatedMergedPriceInfoList);
				pastDatesList = filterPastDates(tempMergedList, vkp0priceInfo);
				updatedMergedPriceInfoList = filterPriceInfoList(tempMergedList, vkp0priceInfo);
			}
			List<PriceInfo> mergedPriceInfoList = processVkp0(vkp0priceInfo, tempVka0List, updatedMergedPriceInfoList);

			updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
			updatedMergedPriceInfoList.addAll(pastDatesList);
			updatedMergedPriceInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());
		}
		if (tempVkp0List.isEmpty()) {
			updatedMergedPriceInfoList.addAll(tempVka0List);
		}
		//List<PriceInfo> finalMergeInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());

		Collections.sort(updatedMergedPriceInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);

		return updatedMergedPriceInfoList;
	}

	/* Filters prices earlier to the given vkp0 price and adds those to a list and adds other prices to a different list.
	 This will stop the earlier prices being processed again and will add them unchanged. */

	private List<PriceInfo> filterPastDates(final List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
		List<PriceInfo> pastDatesList = new ArrayList<>();
		for (PriceInfo tempPriceInfo : priceInfoList) {
			if (!tempPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
				pastDatesList.add(tempPriceInfo);
			}
		}
		Collections.sort(pastDatesList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		PriceInfo pastPriceInfo = pastDatesList.get(pastDatesList.size() - 1);
		List<PriceInfo> updatedPastDatesList = pastDatesList.stream().filter(priceInfo1 -> !priceInfo1.equals(pastPriceInfo)).collect(Collectors.toList());
		updatedPastDatesList.addAll(updatedPastDatesList);
		return pastDatesList;
	}

	private List<PriceInfo> filterPastDatesForVka0(final List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
		List<PriceInfo> pastDatesList = new ArrayList<>();
		for (PriceInfo tempPriceInfo : priceInfoList) {
			//	if (!tempPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
			if (tempPriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom())) {
				pastDatesList.add(tempPriceInfo);
			}
		}
		Collections.sort(pastDatesList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		PriceInfo pastPriceInfo = pastDatesList.get(pastDatesList.size() - 1);
		List<PriceInfo> updatedPastDatesList = pastDatesList.stream().filter(priceInfo1 -> !priceInfo1.equals(pastPriceInfo)).collect(Collectors.toList());
		updatedPastDatesList.addAll(updatedPastDatesList);
		return pastDatesList;
	}


	private List<PriceInfo> filterPriceInfoList(final List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
		List<PriceInfo> updatedPriceInfoList = new ArrayList<>();
		List<PriceInfo> pastDatesList = new ArrayList<>();

		for (PriceInfo tempPriceInfo : priceInfoList) {
			if (tempPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
				updatedPriceInfoList.add(tempPriceInfo);
			} else {
				pastDatesList.add(tempPriceInfo);
			}
		}
		Collections.sort(pastDatesList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		PriceInfo pastPriceInfo = pastDatesList.get(pastDatesList.size() - 1);
		updatedPriceInfoList.add(pastPriceInfo);
		return updatedPriceInfoList;
	}

	private List<PriceInfo> processVkp0(final PriceInfo vkp0PriceInfo, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> fullPriceInfoList) {
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
		if (fullPriceInfoList != null) {
			mergedPriceInfoList.addAll(fullPriceInfoList);
		}
		mergedPriceInfoList.add(vkp0PriceInfo);
		List<PriceInfo> updatedMergedPriceInfoList = new ArrayList<>();
		List<PriceInfo> pastDatesList = new ArrayList<>();

		for (PriceInfo vka0PriceInfo : vka0PriceInfoList) {
			//TODO
			if (!updatedMergedPriceInfoList.isEmpty()) {
				List<PriceInfo> tempMergedList = new ArrayList<>(updatedMergedPriceInfoList);
				pastDatesList = filterPastDatesForVka0(tempMergedList, vka0PriceInfo);
				updatedMergedPriceInfoList = filterPriceInfoList(tempMergedList, vka0PriceInfo);
			} else {
				updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
			}
			mergedPriceInfoList = arrangeLayers(updatedMergedPriceInfoList, vka0PriceInfo);
			updatedMergedPriceInfoList = new ArrayList<>();
			updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
			updatedMergedPriceInfoList.addAll(pastDatesList);
			updatedMergedPriceInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());

		}
		if (vka0PriceInfoList.isEmpty()) {
			updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
		}


		return updatedMergedPriceInfoList;
	}

	private List<PriceInfo> arrangeLayers(final List<PriceInfo> priceInfoList, final PriceInfo newPriceInfo) {
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
		List<PriceInfo> updatedMergedPriceInfoList = new ArrayList<>();
		for (final PriceInfo priceInfo : mergedPriceInfoList) {
			if (isVkp0EqualToVka0(newPriceInfo, priceInfo)) {
				updatedMergedPriceInfoList = arrangeEqualVkp0AndVkA0Layers(newPriceInfo, mergedPriceInfoList, priceInfo);
			} else if (newPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
				updatedMergedPriceInfoList = arrangeLayersWhenNewPriceInfoValidFromIsEarlier(newPriceInfo, mergedPriceInfoList, priceInfo);
			} else if (newPriceInfo.getValidFrom().equals(priceInfo.getValidFrom())) {
				updatedMergedPriceInfoList = arrangeEqualValidFromLayers(newPriceInfo, mergedPriceInfoList, priceInfo);
			} else if (newPriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && (newPriceInfo.getValidTo().isAfter(priceInfo.getValidTo()) || (newPriceInfo.getValidTo().isEqual(priceInfo.getValidTo())))) {
				updatedMergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, newPriceInfo);

			} else if (checkIfNewPriceInfoIsEarlier(newPriceInfo, priceInfo)) {
				updatedMergedPriceInfoList = arrangeLayersWhenNewPriceInfoIsEarlier(newPriceInfo, mergedPriceInfoList, priceInfo);
			}
		}
		return updatedMergedPriceInfoList;
	}

	private List<PriceInfo> arrangeLayersWhenNewPriceInfoIsEarlier(final PriceInfo vka0PriceInfo, List<PriceInfo> mergedPriceInfoList, final PriceInfo priceInfo) {
		mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
		if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
			if (vka0PriceInfo.getValidTo().isAfter(priceInfo.getValidFrom()) || vka0PriceInfo.getValidTo().isEqual(priceInfo.getValidFrom())) {
				if (mergedPriceInfoList.contains(priceInfo)) {
					mergedPriceInfoList.remove(priceInfo);
				}
				PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
				mergedPriceInfoList.add(tempVkp0PriceInfo);
			}
		}
		return mergedPriceInfoList;
	}

	private boolean checkIfNewPriceInfoIsEarlier(final PriceInfo vka0PriceInfo, final PriceInfo priceInfo) {
		return vka0PriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo()));
	}

	private List<PriceInfo> arrangeEqualValidFromLayers(final PriceInfo vka0PriceInfo, List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
		if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
			mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
			if (mergedPriceInfoList.contains(priceInfo)) {
				mergedPriceInfoList.remove(priceInfo);
			}
			PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
			mergedPriceInfoList.add(tempVkp0PriceInfo);
		}
		if (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo())) {
			if (mergedPriceInfoList.contains(priceInfo)) {
				mergedPriceInfoList.remove(priceInfo);
			}
			PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
			mergedPriceInfoList.add(tempVkp0PriceInfo);

		}
		return mergedPriceInfoList;
	}

	private List<PriceInfo> arrangeLayersWhenNewPriceInfoValidFromIsEarlier(final PriceInfo vka0PriceInfo, List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
		if (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo())) {
			if (mergedPriceInfoList.contains(priceInfo)) {
				mergedPriceInfoList.remove(priceInfo);
			}
			PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
			mergedPriceInfoList.add(tempVkp0PriceInfo);
		}
		if (!priceInfo.getValidTo().isBefore(vka0PriceInfo.getValidFrom())) {
			if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
				if (mergedPriceInfoList.contains(priceInfo)) {
					mergedPriceInfoList.remove(priceInfo);
				}
				PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, null, vka0PriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
				mergedPriceInfoList.add(tempVkp0PriceInfo);
			} else {
				mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, priceInfo);
			}
		}
		mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
		return mergedPriceInfoList;
	}

	private List<PriceInfo> arrangeEqualVkp0AndVkA0Layers(final PriceInfo vka0PriceInfo, List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
		mergedPriceInfoList = removePriceInfo(mergedPriceInfoList, priceInfo);
		mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
		return mergedPriceInfoList;
	}

	private List<PriceInfo> removePriceInfo(List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
		List<PriceInfo> updatedPriceInfoList = new ArrayList<>(priceInfoList);
		updatedPriceInfoList.remove(priceInfo);
		return updatedPriceInfoList;
	}

	private List<PriceInfo> addToListIfPriceInfoDoesNotExist(final List<PriceInfo> priceInfoList, final PriceInfo priceInfo) {
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
		if (!mergedPriceInfoList.contains(priceInfo)) {
			mergedPriceInfoList.add(priceInfo);
		}
		return mergedPriceInfoList;
	}

	//TODO to create common logic

	private PriceInfo createPriceInfo(final PriceInfo priceInfo, final LocalDate fromDate, final LocalDate toDate) {
		PriceInfo tempVkp0PriceInfo = new PriceInfo();
		if (fromDate != null) {
			tempVkp0PriceInfo.setValidFrom(fromDate);
		} else {
			tempVkp0PriceInfo.setValidFrom(priceInfo.getValidFrom());
		}
		if (toDate != null) {
			tempVkp0PriceInfo.setValidTo(toDate);
		} else {
			tempVkp0PriceInfo.setValidTo(priceInfo.getValidTo());
		}

		tempVkp0PriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
		tempVkp0PriceInfo.setLastUpdated(priceInfo.getLastUpdated());
		tempVkp0PriceInfo.setMessageId(priceInfo.getMessageId());
		tempVkp0PriceInfo.setAmount(priceInfo.getAmount());
		tempVkp0PriceInfo.setConditionType(priceInfo.getConditionType());
		tempVkp0PriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
		tempVkp0PriceInfo.setUnitQty(priceInfo.getUnitQty());
		return tempVkp0PriceInfo;
	}

	private boolean isVkp0EqualToVka0(final PriceInfo vka0PriceInfo, final PriceInfo priceInfo) {
		return vka0PriceInfo.getValidFrom().equals(priceInfo.getValidFrom()) && vka0PriceInfo.getValidTo().equals(priceInfo.getValidTo());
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
				final List<PriceInfo> updatedVkp0Dates = priceArranger.mergePriceInfoLists(existingPriceByCurrency.getVkp0PriceInfoList(), newPriceByCurrency.getVkp0PriceInfoList());
				final List<PriceInfo> updatedVka0Dates = priceArranger.mergePriceInfoLists(existingPriceByCurrency.getVka0PriceInfoList(), newPriceByCurrency.getVka0PriceInfoList());

				newPriceByCurrency.setVkp0PriceInfoList(updatedVkp0Dates);
				newPriceByCurrency.setVka0PriceInfoList(updatedVka0Dates);

				updatedPriceByCurrencyList.add(newPriceByCurrency);
			} else {
				updatedPriceByCurrencyList.add(existingPriceByCurrency);
			}
		}
		return updatedPriceByCurrencyList;
	}

	public List<PriceInfo> splitAndMergeDates(final List<PriceInfo> existingPricePriceInfoList, final List<PriceInfo> newPriceInfoList) {
		List<PriceInfo> updatedPriceInfo = new ArrayList<>();

		if (!newPriceInfoList.isEmpty()) {
			updatedPriceInfo.addAll(newPriceInfoList);
			for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
				final List<PriceInfo> mergedExistingPriceInfoList = splitAndMergeDates(existingPriceInfo, newPriceInfoList);
				updatedPriceInfo.addAll(mergedExistingPriceInfoList);
			}

			Collections.sort(updatedPriceInfo, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		} else {
			updatedPriceInfo.addAll(existingPricePriceInfoList);
		}
		return updatedPriceInfo;
	}

	private List<PriceInfo> splitAndMergeDates(final PriceInfo priceInfo, final List<PriceInfo> priceInfoList) {
		final List<PeriodOfTime> freePeriodsOfTime = getFreePeriodsOfTime(priceInfoList);
		final List<PriceInfo> updatedPriceInfoList = new ArrayList<>();
		final LocalDate validFrom = priceInfo.getValidFrom();
		final LocalDate validTo = priceInfo.getValidTo();
		LocalDate updatedValidFrom = null;
		LocalDate updatedValidTo = null;
		for (final PeriodOfTime freePeriodOfTime : freePeriodsOfTime) {
			final LocalDate freeStartDate = freePeriodOfTime.getStart();
			final LocalDate freeEndDate = freePeriodOfTime.getEnd();
			if (validFrom.isBefore(freeStartDate) || validFrom.equals(freeStartDate)) {
				if (validTo.isAfter(freeStartDate)) {
					updatedValidFrom = freeStartDate;
					updatedValidTo = validTo.isAfter(freeEndDate) ? freeEndDate : validTo;
				}
			} else if (validFrom.isBefore(freeEndDate)) {
				updatedValidFrom = validFrom;
				updatedValidTo = validTo.isBefore(freeEndDate) ? validTo : freeEndDate;
			}
			if (updatedValidFrom != null && updatedValidTo != null) {
				final PriceInfo newPriceInfo = new PriceInfo();
				newPriceInfo.setUnitQty(priceInfo.getUnitQty());
				newPriceInfo.setLastUpdated(priceInfo.getLastUpdated());
				newPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
				newPriceInfo.setAmount(priceInfo.getAmount());
				newPriceInfo.setConditionType(priceInfo.getConditionType());
				newPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
				newPriceInfo.setMessageId(priceInfo.getMessageId());
				newPriceInfo.setValidFrom(updatedValidFrom);
				newPriceInfo.setValidTo(updatedValidTo);
				updatedPriceInfoList.add(newPriceInfo);
			}
		}
		return updatedPriceInfoList;
	}

	private List<PeriodOfTime> getFreePeriodsOfTime(final List<PriceInfo> priceInfoList) {
		final LocalDate startDate = LocalDate.parse("2000-01-01");
		PriceInfo previousPriceInfo = null;
		final List<PeriodOfTime> freePeriodsOfTime = new ArrayList<PeriodOfTime>();
		for (final PriceInfo priceInfo:priceInfoList) {
			if (previousPriceInfo == null) {
				freePeriodsOfTime.add(new PeriodOfTime(startDate, priceInfo.getValidFrom().minusDays(1)));
			} else {
				final LocalDate previousEndDate = previousPriceInfo.getValidTo();
				final LocalDate currentStartDate = priceInfo.getValidFrom();
				if (!areAdjacentDates(previousEndDate, currentStartDate)) {
					freePeriodsOfTime.add(new PeriodOfTime(previousEndDate.plusDays(1), currentStartDate.minusDays(1)));
				}
			}
			previousPriceInfo = priceInfo;
		}
		if (!periodsOfTimeContainsEndOfTime(freePeriodsOfTime) && !previousPriceInfo.getValidTo().equals(END_OF_TIME)) {
			freePeriodsOfTime.add(new PeriodOfTime(previousPriceInfo.getValidTo().plusDays(1), END_OF_TIME));
		}
		return freePeriodsOfTime;
	}

	private boolean areAdjacentDates(final LocalDate date1, final LocalDate date2) {
		return date1.plusDays(1).equals(date2);
	}

	private boolean periodsOfTimeContainsEndOfTime(final List<PeriodOfTime> periodOfTimeList) {
		return periodOfTimeList.stream().anyMatch(periodOfTime -> periodOfTime.getEnd().equals(END_OF_TIME));
	}

	private boolean checkIfExistingPriceIsPresentInNewPriceList(PriceInfo existingPriceInfo, List<PriceInfo> updatedPriceInfo) {
		for (PriceInfo priceInfo : updatedPriceInfo) {
			if (isVkp0EqualToVka0(priceInfo, existingPriceInfo)) {
				return true;
			}
		}
		return false;
	}

	public List<PriceHierarchy> filterByNodeId(final Price price, final String nodeId) {
		return price.getPriceHierarchies().stream().filter(t -> t.getNodeId().equalsIgnoreCase(nodeId)).collect(Collectors.toList());
	}

	public List<PriceHierarchy> filterExistingPriceByNodeId(final Price existingPrice, final Price newPrice) {
		String nodeId = newPrice.getPriceHierarchies().get(0).getNodeId();
		return filterByNodeId(existingPrice, nodeId);
	}

	public boolean checkPriceIsLatest(final Price newPrice, final Price existingPrice) {
		return existingPrice == null || isPriceWithLatestUpdateForNode(newPrice, existingPrice);
	}

	private boolean isPriceWithLatestUpdateForNode(final Price newPrice, final Price existingPrice) {
		final PriceHierarchy newNode = newPrice.getPriceHierarchies().get(0);

		final PriceHierarchy existingNode = existingPrice.getPriceHierarchies().stream().filter(node -> node.getNodeId().equals(newNode.getNodeId())).findFirst().orElse(null);

		return existingNode == null || newNode.getLastUpdated().isAfter(existingNode.getLastUpdated());
	}

	private boolean isDateMatchingDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return newPriceInfo.getValidFrom().isEqual(existingPriceInfo.getValidFrom());
	}

	private boolean isPriceInfoWithValidFromInPriceInfoList(final PriceInfo searchPriceInfo, final List<PriceInfo> priceInfoList) {
		return priceInfoList.stream().map(priceInfo -> priceInfo.getValidFrom()).anyMatch(priceInfo -> priceInfo.equals(searchPriceInfo.getValidFrom()));
	}

	private boolean checkNewPriceStartDateIsBetweenExistingPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo()));
	}

	private boolean checkExistingPriceStartDateIsBetweenNewPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidTo().isAfter(existingPriceInfo.getValidFrom()));
	}

	private boolean checkNewPriceEndDateIsBeforeExistingPriceEndDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidTo().isBefore(existingPriceInfo.getValidTo()));
	}

}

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
		Map<List<PriceInfo>, Boolean> updatedMergedPriceInfoMap= new HashMap<>();
		List<PriceInfo> pastDatesList = new ArrayList<>();
		for (PriceInfo vkp0priceInfo : tempVkp0List) {
			if (!updatedMergedPriceInfoList.isEmpty()) {
				List<PriceInfo> tempMergedList = new ArrayList<>(updatedMergedPriceInfoList);
				updatedMergedPriceInfoMap = filterVkp0Prices(tempMergedList, vkp0priceInfo);
				updatedMergedPriceInfoList = updatedMergedPriceInfoMap.entrySet().stream().filter(x -> x.getValue().equals(true)).map(Map.Entry::getKey).flatMap(List::stream).collect(Collectors.toList());
				pastDatesList = updatedMergedPriceInfoMap.entrySet().stream().filter(x -> x.getValue().equals(false)).map(Map.Entry::getKey).flatMap(List::stream).collect(Collectors.toList());
//				for(Map.Entry<List<PriceInfo> , Boolean> entry : updatedMergedPriceInfoMap.entrySet()) {
//					if (entry.getValue().equals(true)) {
//						updatedMergedPriceInfoList.addAll(entry.getKey());
//
//					} else {
//						pastDatesList.addAll(entry.getKey());
//					}
//				}
				//updatedMergedPriceInfoList.addAll(pastDatesList);
			}
			List<PriceInfo> mergedPriceInfoList = processVkp0(vkp0priceInfo, tempVka0List, updatedMergedPriceInfoList);

			updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
			updatedMergedPriceInfoList.addAll(pastDatesList);
		}
		if (tempVkp0List.isEmpty()) {
			updatedMergedPriceInfoList.addAll(tempVka0List);
		}
		List<PriceInfo> finalMergeInfoList = updatedMergedPriceInfoList.stream().distinct().collect(Collectors.toList());

		Collections.sort(finalMergeInfoList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);

		return finalMergeInfoList;
	}

	private Map<List<PriceInfo>, Boolean> filterVkp0Prices(final List<PriceInfo> priceInfoList, PriceInfo priceInfo) {
		Map<List<PriceInfo>, Boolean> updatedPriceInfoMap = new HashMap<>();
		List<PriceInfo> updatedPriceInfoList = new ArrayList<>();
		List<PriceInfo> pastDatesList = new ArrayList<>();
		for (PriceInfo tempPriceInfo : priceInfoList) {
			//if(tempPriceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
			if (tempPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
				updatedPriceInfoList.add(tempPriceInfo);
			} else {
				pastDatesList.add(tempPriceInfo);
			}
		}
		Collections.sort(pastDatesList, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		PriceInfo pastPriceInfo = pastDatesList.get(pastDatesList.size() - 1);
		//PriceInfo pastPriceInfo =
		List<PriceInfo> updatedPastDatesList = new ArrayList<>();
		// = pastDatesList.stream().filter(priceInfo1 -> !priceInfo1.equals(pastPriceInfo)).collect(Collectors.toList());
		for(PriceInfo priceInfo1 : pastDatesList) {
			if (!priceInfo1.equals(pastPriceInfo)) {
				updatedPastDatesList.add(priceInfo1);
			}
		}
		updatedPriceInfoList.add(pastPriceInfo);
		updatedPriceInfoMap.put(updatedPriceInfoList, true);
		updatedPriceInfoMap.put(updatedPastDatesList, false);
		return updatedPriceInfoMap;
	}

	private List<PriceInfo> processVkp0(final PriceInfo vkp0PriceInfo, final List<PriceInfo> vka0PriceInfoList, final List<PriceInfo> fullPriceInfoList) {
		Map<PriceInfo, Boolean> mergedPriceInfoMap = new HashMap<>();
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
		if (fullPriceInfoList != null) {
			mergedPriceInfoList.addAll(fullPriceInfoList);
		}
		mergedPriceInfoList.add(vkp0PriceInfo);
		List<PriceInfo> updatedMergedPriceInfoList = new ArrayList<>();
		for (PriceInfo vka0PriceInfo : vka0PriceInfoList) {
			//	if (!mergedPriceInfoMap.isEmpty()) {
			//	mergedPriceInfoList = new ArrayList<>();
			//		for (PriceInfo priceInfo : mergedPriceInfoMap.keySet()) {
			//			mergedPriceInfoList.add(priceInfo);
//					if (mergedPriceInfoMap.get(priceInfo).equals(false)) {
//						mergedPriceInfoList.add(priceInfo);
//					} else {
//						updatedMergedPriceInfoList.add(priceInfo);
//					}
			//		}
			//	}
			mergedPriceInfoList = arrangeLayers(mergedPriceInfoList, vka0PriceInfo);
			//mergedPriceInfoList = new ArrayList<>(mergedPriceInfoMap.keySet());
		}

		updatedMergedPriceInfoList.addAll(mergedPriceInfoList);
		return updatedMergedPriceInfoList;
	}

	private List<PriceInfo> arrangeLayers(final List<PriceInfo> priceInfoList, final PriceInfo vka0PriceInfo) {
		//Map<PriceInfo, Boolean> mergedPriceInfoMap = new HashMap<>();
		List<PriceInfo> mergedPriceInfoList = new ArrayList<>(priceInfoList);
		for (final PriceInfo priceInfo : mergedPriceInfoList) {
			if (isVkp0EqualToVka0(vka0PriceInfo, priceInfo)) {
//				if (mergedPriceInfoList.contains(priceInfo)) {
//					mergedPriceInfoList.remove(priceInfo);
//				}
				mergedPriceInfoList = removePriceInfo(mergedPriceInfoList, priceInfo);
				mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);

				//mergedPriceInfoList.add(vka0PriceInfo);
				//mergedPriceInfoMap.put(vka0PriceInfo, false);
			} else if (vka0PriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom())) {
				if (!priceInfo.getValidTo().isBefore(vka0PriceInfo.getValidFrom())) {
					if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
						if (mergedPriceInfoList.contains(priceInfo)) {
							mergedPriceInfoList.remove(priceInfo);
						}
						PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, null, vka0PriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
						//mergedPriceInfoMap.put(tempVkp0PriceInfo, true);
						mergedPriceInfoList.add(tempVkp0PriceInfo);
					} else {
						//mergedPriceInfoMap = addToMapIfPriceInfoDoesNotExist(mergedPriceInfoMap, priceInfo);
						mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, priceInfo);
					}
				}
				//mergedPriceInfoMap = addToMapIfPriceInfoDoesNotExist(mergedPriceInfoMap, vka0PriceInfo);
				mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);

				if (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo())) {
					if (mergedPriceInfoList.contains(priceInfo)) {
						mergedPriceInfoList.remove(priceInfo);
					}
					PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
					mergedPriceInfoList.add(tempVkp0PriceInfo);
					//	mergedPriceInfoMap.put(tempVkp0PriceInfo, false);
				}
			} else if (vka0PriceInfo.getValidFrom().equals(priceInfo.getValidFrom())) {
				if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
					//mergedPriceInfoMap = addToMapIfPriceInfoDoesNotExist(mergedPriceInfoMap, vka0PriceInfo);
					mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
					if (mergedPriceInfoList.contains(priceInfo)) {
						mergedPriceInfoList.remove(priceInfo);
					}
					PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
					//mergedPriceInfoMap.put(tempVkp0PriceInfo, false);
					mergedPriceInfoList.add(tempVkp0PriceInfo);


				}
				if (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo())) {
					if (mergedPriceInfoList.contains(priceInfo)) {
						mergedPriceInfoList.remove(priceInfo);
					}
					PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
					//	mergedPriceInfoMap.put(tempVkp0PriceInfo, false);
					mergedPriceInfoList.add(tempVkp0PriceInfo);

				}
			} else if (vka0PriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && (vka0PriceInfo.getValidTo().isAfter(priceInfo.getValidTo()) || (vka0PriceInfo.getValidTo().isEqual(priceInfo.getValidTo())))) {
				//mergedPriceInfoMap = addToMapIfPriceInfoDoesNotExist(mergedPriceInfoMap, vka0PriceInfo);
				mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);

			} else if (vka0PriceInfo.getValidFrom().isBefore(priceInfo.getValidFrom()) && (vka0PriceInfo.getValidTo().isBefore(priceInfo.getValidTo()))) {
				//	mergedPriceInfoMap = addToMapIfPriceInfoDoesNotExist(mergedPriceInfoMap, vka0PriceInfo);
				mergedPriceInfoList = addToListIfPriceInfoDoesNotExist(mergedPriceInfoList, vka0PriceInfo);
				if (priceInfo.getConditionTypeSap().equals(PriceEnums.ConditionTypeSap.VKP0)) {
					if(vka0PriceInfo.getValidTo().isAfter(priceInfo.getValidFrom()) || vka0PriceInfo.getValidTo().isEqual(priceInfo.getValidFrom())) {
						if (mergedPriceInfoList.contains(priceInfo)) {
							mergedPriceInfoList.remove(priceInfo);
						}
						//PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, null, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS));
						PriceInfo tempVkp0PriceInfo = createPriceInfo(priceInfo, vka0PriceInfo.getValidTo().plus(1, ChronoUnit.DAYS), null);
						//	mergedPriceInfoMap.put(tempVkp0PriceInfo, true);
						mergedPriceInfoList.add(tempVkp0PriceInfo);
					}
				}
				//mergedPriceInfoMap = addToMapIfPriceInfoDoesNotExist(mergedPriceInfoMap, vka0PriceInfo);


			}


		}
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
				final List<PriceInfo> updatedVkp0Dates = splitAndMergeDates(existingPriceByCurrency.getVkp0PriceInfoList(), newPriceByCurrency.getVkp0PriceInfoList());
				final List<PriceInfo> updatedVka0Dates = splitAndMergeDates(existingPriceByCurrency.getVka0PriceInfoList(), newPriceByCurrency.getVka0PriceInfoList());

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
		PriceInfo newPriceInfo = null;

		if (!newPriceInfoList.isEmpty()) {
			updatedPriceInfo.addAll(newPriceInfoList);
			newPriceInfo = newPriceInfoList.get(0);
			for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
				boolean addExisting = true;
				if (isDateMatchingDate(newPriceInfo, existingPriceInfo)) {
					break;
				}

				if (checkNewPriceStartDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
					existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
				} else if (checkExistingPriceStartDateIsBetweenNewPriceDate(newPriceInfo, existingPriceInfo)) {
				/* Added checks for handling processing DIRC and MODI one after the other.
				   If new price end date is after the existing price end date, we can skip adding the existing price
				   else we modify the existing price end date accordingly and add it*/
					if (checkNewPriceEndDateIsBeforeExistingPriceEndDate(newPriceInfo, existingPriceInfo)) {
						existingPriceInfo.setValidFrom(newPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS));
						addExisting = true;
					} else {
						addExisting = false;
					}
				}
				if (checkIfExistingPriceIsPresentInNewPriceList(existingPriceInfo, updatedPriceInfo)) {
					addExisting = false;
				}
				if (addExisting) {
					updatedPriceInfo.add(existingPriceInfo);
				}
			}

			Collections.sort(updatedPriceInfo, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
		} else {
			updatedPriceInfo.addAll(existingPricePriceInfoList);
		}
		return updatedPriceInfo;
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

	private boolean checkNewPriceEndDateIsBeforeExistingPriceEndDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
		return (newPriceInfo.getValidTo().isBefore(existingPriceInfo.getValidTo()));
	}

}

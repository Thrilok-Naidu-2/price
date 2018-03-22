package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceFilterPostProcessor {

	public <T extends Price> List<T> filterPrices(List<T> pagedChunk, String salesOrg, String priceList, List<String> stores) {
		// remove unwanted price hierarchies

		List<T> filteredPrices = pagedChunk.stream().map(price -> filterPriceForRequiredNodeIds(price, salesOrg, priceList, stores)).collect(Collectors.toList());

		List<T>  prices =  filteredPrices.stream().map(price -> filterPriceListForCurrentPrices(price)).collect(Collectors.toList());

		return prices;
	}

	private <T extends Price> T filterPriceForRequiredNodeIds(final T price, String salesOrg, String priceList, List<String> stores) {
		List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().filter(ph -> containsCorrectNodeId(ph, salesOrg, priceList, stores)).collect(Collectors.toList());
		price.setPriceHierarchies(newPriceHierarchyList);
		return price;
	}

	private boolean containsCorrectNodeId(PriceHierarchy ph, String salesOrg, String priceList, List<String> stores) {
		return (ph.getNodeId().equalsIgnoreCase(salesOrg) || ph.getNodeId().equalsIgnoreCase(priceList) || stores.stream().anyMatch(ph.getNodeId()::equalsIgnoreCase));
	}

	private <T extends Price> T filterPriceListForCurrentPrices(final T price) {
		price.getPriceHierarchies().forEach(priceHierarchy -> priceHierarchy.setPriceInfoList(priceHierarchy.getPriceInfoList().stream().filter(priceInfo -> isCurrentPrice(priceInfo)).collect(Collectors.toList())));
		List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().filter(priceHierarchy -> !priceHierarchy.getPriceInfoList().isEmpty()).collect(Collectors.toList());
		price.setPriceHierarchies(newPriceHierarchyList);
		return price;
	}

	private boolean isCurrentPrice(final PriceInfo priceInfo) {
		LocalDate yesterday = LocalDate.now().minusDays(1);
		LocalDate validTo = priceInfo.getValidTo();
		if (validTo.isAfter(yesterday)) {
			return true;
		} else return false;
	}

}

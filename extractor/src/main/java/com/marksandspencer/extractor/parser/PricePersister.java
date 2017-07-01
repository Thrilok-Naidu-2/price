package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.repository.PriceRepository;

import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PricePersister {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceRepository priceRepository;

	@Autowired
	private PriceRepositoryImpl priceRepositoryImpl;

	public void savePrice(final List<Price> priceList) {
		boolean status = true;
		final int priceSize = ( priceList != null ? priceList.size() : 0 );
		int index = 1;
		for (Price newPrice: priceList) {
			logger.info("Storing Price " + index + " of " + priceSize + " prices found. The current price's productID is: " + newPrice.getProductId());
			final List<PriceHierarchy> newPriceHierarchies = newPrice.getPriceHierarchies();
			final PriceHierarchy priceHierarchy = newPriceHierarchies.get(0);
			final List<PriceInfo> newPriceInfoList = priceHierarchy.getPriceInfoList();
			arrangeDatesInSequence(newPriceInfoList);
			//TODO can be improved by using hierarchytype in the query. need to be looked when moved to pure mongo
			final Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
			if (existingPrice == null) {
				priceRepository.save(newPrice);
				logger.info("Price with product ID: " + newPrice.getProductId() + " saved successfully");
			} else if (existingPrice != null)  {
				logger.info("Price with product ID: " + newPrice.getProductId() + " already exists");
				final List<PriceHierarchy> existingPriceHierarchies = filterByHierarchyType(existingPrice, priceHierarchy.getHierarchyType());
				if (existingPriceHierarchies != null && existingPriceHierarchies.size() > 0) {
					final PriceHierarchy existingPriceHierarchy = existingPriceHierarchies.get(0);
					final List<PriceInfo> existingPricePriceInfoList = existingPriceHierarchy.getPriceInfoList();
					final PriceInfo newPriceInfo = newPriceInfoList.get(0);
					for (PriceInfo existingPriceInfo: existingPricePriceInfoList) {
						if (status) {
							if (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo())) {
								existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
								status = false;
							}
							newPriceInfoList.add(existingPriceInfo);
						}
					}
					Collections.sort(priceHierarchy.getPriceInfoList(), (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
					priceRepositoryImpl.removePriceHierarchy(existingPrice.getProductId(), existingPriceHierarchy.getHierarchyType());
				}
				priceRepositoryImpl.updateHierarchy(newPrice);
				logger.info("Price with product ID: " + newPrice.getProductId() + " updated successfully");
			}
			index++;
		}
	}

	//TODO may be after some more sample data is tested in dev environment
	private void arrangeDatesInSequence(final List<PriceInfo> priceInfoList) {
		LocalDate tempValidFrom = null;
		LocalDate tempValidTo = null;
		for (PriceInfo priceInfo : priceInfoList) {
			if (priceInfo.getPriceTypeIndicator().equalsIgnoreCase(Constant.MARKDOWNPRICEINDICATOR)) {
				tempValidFrom = priceInfo.getValidFrom();
				tempValidTo = priceInfo.getValidTo();
			} else {
				if (tempValidFrom != null & tempValidTo != null) {
					if (priceInfo.getValidFrom().isBefore(tempValidTo)) {
						priceInfo.setValidFrom(tempValidTo);
					}
				}
			}
		}
	}

	private List<PriceHierarchy> filterByHierarchyType(final Price price, final String hierarchyType) {
		return  price.getPriceHierarchies().stream().filter(t -> t.getHierarchyType().equalsIgnoreCase(hierarchyType)).collect(Collectors.toList());
	}

}

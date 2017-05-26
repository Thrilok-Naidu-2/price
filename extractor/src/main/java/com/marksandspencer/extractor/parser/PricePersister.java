package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.Price;
import com.marksandspencer.extractor.domain.PriceInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PricePersister {

	@Autowired
	private MongoOperations mongoOperations;


	private PriceInfo createPriceInfo(final PriceInfo existingPriceInfo) {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setAmount(existingPriceInfo.getAmount());
		priceInfo.setValidFrom(existingPriceInfo.getValidFrom());
		priceInfo.setValidTo(existingPriceInfo.getValidTo());
		return priceInfo;
	}

	private boolean isEndofTime(final LocalDate date) {
		final LocalDate formatted = LocalDate.parse("99991231", DateTimeFormatter.BASIC_ISO_DATE);
		if (date.isEqual(formatted)) {
			return true;
		} else {
			return false;
		}
	}


	public List<PriceInfo>  persistPriceWithValidTimeAsEndOfTime(final Price newPrice, List<PriceInfo> existingPricePriceInfoList, final PriceInfo newPriceInfo, final List<PriceInfo> priceInfos) {
		boolean status = true;

		priceInfos.add(newPriceInfo);
		for (PriceInfo existingPriceInfo: existingPricePriceInfoList) {
			if (status) {
				if (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo())) {
					existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
					status = false;
				} else {
					//newPrice.getPriceInfoList().add(existingPriceInfo);
				}
				priceInfos.add(existingPriceInfo);
			}
		}
		return priceInfos;
	}

	public Price persistPricesWithContinuousValidTime(final Price newPrice, final List<PriceInfo> existingPricePriceInfoList, final PriceInfo newPriceInfo) {
		boolean status = true;
		for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
			if (status) {
				if (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo())) {
					if (isEndofTime(existingPriceInfo.getValidTo())) {
						final PriceInfo existingPriceInfo1 = createPriceInfo(existingPriceInfo);
						existingPriceInfo1.setValidFrom(newPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS));
						newPrice.getPriceInfoList().add(existingPriceInfo1);
					}
					existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
					newPrice.getPriceInfoList().add(existingPriceInfo);
					status = false;
				} else {
					newPrice.getPriceInfoList().add(existingPriceInfo);
				}
			} else {
				if (newPriceInfo.getValidTo().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidTo().isBefore(existingPriceInfo.getValidTo())) {
					existingPriceInfo.setValidFrom(newPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS));
					newPrice.getPriceInfoList().add(existingPriceInfo);
				}
			}
		}
		return newPrice;
	}


	public void persistPrice(final List<Price> priceList) {
		List<PriceInfo> priceInfos = new ArrayList<>();
		for (Price newPrice: priceList) {
			final String collectionName = newPrice.getSiteNo().equalsIgnoreCase("Z200") ? "price_mainchain" : "price_outlet";
			final List<Price> existingPriceList = mongoOperations.find(new Query(Criteria.where("articleNo").is(newPrice.getArticleNo())), Price.class, collectionName);
			if (existingPriceList != null && existingPriceList.size() > 0) {
				final Price existingPrice = existingPriceList.get(0);
				List<PriceInfo> existingPricePriceInfoList = existingPrice.getPriceInfoList();
				final List<PriceInfo> newPriceInfoList = newPrice.getPriceInfoList();
				for (PriceInfo newPriceInfo:newPriceInfoList) {
					if (isEndofTime(newPriceInfo.getValidTo())) {
						existingPricePriceInfoList = persistPriceWithValidTimeAsEndOfTime(newPrice, existingPricePriceInfoList, newPriceInfo, priceInfos);
					} else {
						//updatedPrice=  persistPricesWithContinuousValidTime(newPrice, existingPricePriceInfoList, newPriceInfo);
					}
				}
				newPrice.setPriceInfoList(existingPricePriceInfoList);
				Collections.sort(newPrice.getPriceInfoList(), (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
				mongoOperations.remove(new Query(Criteria.where("articleNo").is(newPrice.getArticleNo())), Price.class, collectionName);
				mongoOperations.save(newPrice, collectionName);
			} else {
				mongoOperations.save(newPrice, collectionName);

			}
		}
	}

/*	public void processPriceInfo(final Price newPrice, final List<PriceInfo> existingPricePriceInfoList, final String collectionName) {
		Price updatedPrice = null;
		final List<PriceInfo> newPriceInfoList = newPrice.getPriceInfoList();
		for (PriceInfo newPriceInfo: newPriceInfoList) {
			if (isEndofTime(newPriceInfo.getValidTo())) {
				updatedPrice =  persistPriceWithValidTimeAsEndOfTime(newPrice, existingPricePriceInfoList, newPriceInfo);
			} else {
				updatedPrice = persistPricesWithContinuousValidTime(newPrice, existingPricePriceInfoList, newPriceInfo);
			}
			Collections.sort(updatedPrice.getPriceInfoList(), (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
			mongoOperations.remove(new Query(Criteria.where("articleNo").is(newPrice.getArticleNo())), Price.class, collectionName);
			System.out.println("sachin");
			mongoOperations.save(updatedPrice, collectionName);
			System.out.println("sachin123");
		}
	}*/
}

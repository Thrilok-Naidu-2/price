package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.Price;
import com.marksandspencer.extractor.domain.PriceInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

@Component
public class PricePersister {

	@Autowired
	private MongoOperations mongoOperations;

	public void persistPrice(final List<Price> priceList) {
		boolean status = true;
		for (Price newPrice: priceList) {
			final String collectionName = newPrice.getSiteNo().equalsIgnoreCase("Z200") ? "price_mainchain" : "price_outlet";
			final List<Price> existingPriceList = mongoOperations.find(new Query(Criteria.where("articleNo").is(newPrice.getArticleNo())), Price.class, collectionName);
			if (existingPriceList != null && existingPriceList.size() > 0) {
				final Price existingPrice = existingPriceList.get(0);
				final List<PriceInfo> existingPricePriceInfoList = existingPrice.getPriceInfoList();
				final List<PriceInfo> newPriceInfoList = newPrice.getPriceInfoList();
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
				Collections.sort(newPrice.getPriceInfoList(), (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
				mongoOperations.remove(new Query(Criteria.where("articleNo").is(newPrice.getArticleNo())), Price.class, collectionName);
				mongoOperations.save(newPrice, collectionName);
			} else {
				mongoOperations.save(newPrice, collectionName);

			}
		}
	}
}

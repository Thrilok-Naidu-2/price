package com.marksandspencer.extractor.parser;


import com.marksandspencer.extractor.domain.Price;
import com.marksandspencer.extractor.domain.PriceInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PricePersister {

	@Autowired
	private MongoOperations mongoOperations;

	public void persistPrice(final List<Price> priceList) {
		boolean status = true;
		for (Price price: priceList) {
			final List<Price> newPriceList = new ArrayList<>();
			final List<PriceInfo> newPriceInfoList = new ArrayList<>();
			final PriceInfo newPriceInfo = price.getPriceInfoList().get(0);
			final String collectionName = price.getSiteNo().equalsIgnoreCase("Z200")? "price_mainchain" : "price_outlet";
			final List<Price> existingPriceList = mongoOperations.find(new Query(Criteria.where("articleNo").is(price.getArticleNo())), Price.class, collectionName);
			System.out.println(existingPriceList.size()+ "---existingprice");
			if (existingPriceList != null && existingPriceList.size() > 0) {
				final Price existingPrice = existingPriceList.get(0);
				final List<PriceInfo> existingPricePriceInfoList = existingPrice.getPriceInfoList();
				for (PriceInfo existingPriceInfo: existingPricePriceInfoList) {

					if (status) {
						final PriceInfo priceInfo = createPriceInfo(existingPriceInfo);
						System.out.println(priceInfo.toString());
						price.getPriceInfoList().add(priceInfo);
						if (newPriceInfo.getValidFrom().isAfter(priceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(priceInfo.getValidTo())) {
							priceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
							status = false;
						}
					}
				}
				Collections.sort(price.getPriceInfoList(), (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
				mongoOperations.remove(new Query(Criteria.where("articleNo").is(price.getArticleNo())), Price.class, collectionName);
				System.out.println(price.toString());
				mongoOperations.save(price, collectionName);
			} else {
				mongoOperations.save(price, collectionName);
			}
		}
	}

	private PriceInfo createPriceInfo(final PriceInfo existingPriceInfo) {
		final PriceInfo priceInfo = new PriceInfo();
		priceInfo.setAmount(existingPriceInfo.getAmount());
		priceInfo.setValidFrom(existingPriceInfo.getValidFrom());
		priceInfo.setValidTo(existingPriceInfo.getValidTo());
		return priceInfo;
	}

	public void persistPriceWith(final List<Price> priceList) {
		boolean status = true;
		for (Price price: priceList) {
			final PriceInfo newPriceInfo = price.getPriceInfoList().get(0);
			final String collectionName = price.getSiteNo().equalsIgnoreCase("Z200")? "price_mainchain" : "price_outlet";
			final List<Price> existingPriceList = mongoOperations.find(new Query(Criteria.where("articleNo").is(price.getArticleNo())), Price.class, collectionName);
			final Price existingPrice = existingPriceList.get(0);
			final List<PriceInfo> existingPricePriceInfoList = existingPrice.getPriceInfoList();
			for (PriceInfo existingPriceInfo: existingPricePriceInfoList) {
				if (status) {
					if (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo())) {
						existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
						price.getPriceInfoList().add(existingPriceInfo);
						status = false;

					} else {
						price.getPriceInfoList().add(existingPriceInfo);
					}
				} else {
					if (newPriceInfo.getValidTo().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidTo().isBefore(existingPriceInfo.getValidTo())) {
						existingPriceInfo.setValidFrom(newPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS));
						price.getPriceInfoList().add(existingPriceInfo);
					}
				}
			}
			Collections.sort(price.getPriceInfoList(), (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
			mongoOperations.remove(new Query(Criteria.where("articleNo").is(price.getArticleNo())), Price.class, collectionName);
			mongoOperations.save(price, collectionName);

		}
	}




}

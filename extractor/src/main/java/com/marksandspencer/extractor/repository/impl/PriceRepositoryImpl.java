package com.marksandspencer.extractor.repository.impl;


import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.exception.DataAccessException;
import com.marksandspencer.extractor.repository.PriceRepositoryCustom;
import com.mongodb.BasicDBObject;
import com.mongodb.DBCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class PriceRepositoryImpl implements PriceRepositoryCustom {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private DBCollection priceCollection;

	public void updateHierarchy(final Price price) {
		final BasicDBObject queryDbo = new BasicDBObject();
		queryDbo.put("_id", price.getProductId());

		final List<BasicDBObject> priceInfoDboList = new ArrayList<>();

		for (int i = 0; i < price.getPriceHierarchies().size(); i++) {
			final BasicDBObject hierarchyDbo = new BasicDBObject();

			final List<PriceHierarchy> priceHierarchyList = price.getPriceHierarchies();

			hierarchyDbo.put("hierarchyType", priceHierarchyList.get(i).getHierarchyType());
			final List<PriceInfo> priceInfoList = priceHierarchyList.get(i).getPriceInfoList();

			for (int j = 0; j < priceInfoList.size(); j++) {
				final BasicDBObject priceInfoDbo = new BasicDBObject();
				priceInfoDbo.put("currency", priceInfoList.get(j).getCurrency());
				priceInfoDbo.put("amount", priceInfoList.get(j).getAmount().toString());
				priceInfoDbo.put("priceTypeIndicator", priceInfoList.get(j).getPriceTypeIndicator());
				priceInfoDbo.put("validFrom", convertLocalDateToMongoDate(priceInfoList.get(j).getValidFrom()));
				priceInfoDbo.put("validTo", convertLocalDateToMongoDate(priceInfoList.get(j).getValidTo()));
				priceInfoDboList.add(priceInfoDbo);
			}

			hierarchyDbo.put("priceInfoList", priceInfoDboList);

			final BasicDBObject updateDbo = new BasicDBObject().append("$set", new BasicDBObject("createdTimeStamp", convertLocalDateTimeToMongoDate(price.getCreatedTimeStamp())));
			updateDbo.append("$addToSet", new BasicDBObject("priceHierarchies", hierarchyDbo));

			try {
				priceCollection.update(queryDbo, updateDbo, false, true);
			} catch (Exception exception) {
				throw new DataAccessException("Exception while updating price", exception);
			}
		}
	}


	public void removePriceHierarchy(final String productId, final String hierarchyType) {
		final BasicDBObject queryDbo = new BasicDBObject();
		queryDbo.put("_id", productId);

		final BasicDBObject hierarchyDbo = new BasicDBObject();
		hierarchyDbo.put("hierarchyType", hierarchyType);

		final BasicDBObject removeDbo = new BasicDBObject();
		removeDbo.put("$pull", new BasicDBObject("priceHierarchies", hierarchyDbo));
		try {
			priceCollection.update(queryDbo, removeDbo, true, true);
		} catch (Exception exception) {
			throw new DataAccessException("Exception while removing price", exception);
		}

	}

	private Date convertLocalDateToMongoDate(final LocalDate localDate) {
		final Instant instant = localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
		final Date date = Date.from(instant);
		return date;
	}

	private Date convertLocalDateTimeToMongoDate(final LocalDateTime localDateTime) {
		final Date date = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
		return date;
	}
}

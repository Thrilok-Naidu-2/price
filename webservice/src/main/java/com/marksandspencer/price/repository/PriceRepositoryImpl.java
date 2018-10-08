package com.marksandspencer.price.repository;

import com.marksandspencer.price.domain.RetailPrice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.domain.PageImpl;

import java.time.Instant;
import java.util.Optional;
import java.util.List;
import java.sql.Date;

public class PriceRepositoryImpl {

    private static final String PRICE_FIELD_LAST_UPDATE_SOURCE = "priceHierarchies.lastUpdated";

    private final MongoTemplate mongoTemplate;

    private long total = 0;

    @Autowired
    public PriceRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Page<RetailPrice> listPricesByLastUpdatedSource(Optional<Instant> updatedFrom, final Optional<Instant> updatedTo, final Pageable pageable) {
        Criteria criteria = new Criteria();
        if (updatedFrom.isPresent() && updatedTo.isPresent()) {
            criteria = criteria.and(PRICE_FIELD_LAST_UPDATE_SOURCE).gte(Date.from(updatedFrom.get())).lte(Date.from(updatedTo.get()));
        } else if (updatedFrom.isPresent()) {
            criteria = criteria.and(PRICE_FIELD_LAST_UPDATE_SOURCE).gte(Date.from(updatedFrom.get()));
        } else if (updatedTo.isPresent()) {
            criteria = criteria.and(PRICE_FIELD_LAST_UPDATE_SOURCE).lte(Date.from(updatedTo.get()));
        }
        Query query = new Query().addCriteria(criteria).with(pageable);
       // long total = mongoTemplate.count(query, RetailPrice.class);
        List<RetailPrice> products = mongoTemplate.find(query, RetailPrice.class);
        return new PageImpl<RetailPrice>(products, pageable, total);
    }

}

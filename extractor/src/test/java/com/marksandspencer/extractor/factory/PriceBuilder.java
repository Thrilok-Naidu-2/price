package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.utils.time.InstantUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PriceBuilder {
    private String productId = "000000060121084006";

    private Instant createdTimestamp = InstantUtils.fromIsoDateTime("2017-05-12T07:01:13Z");

    private Instant pastCreatedTimestamp = InstantUtils.fromIsoDateTime("2017-05-12T06:01:13Z");

    private Instant futureCreatedTimestamp = InstantUtils.fromIsoDateTime("2017-05-12T08:01:13Z");

    private List<PriceHierarchy> priceHierarchies = new ArrayList<>();

    public PriceBuilder productId(final String productId) {
        this.productId = productId;

        return this;
    }

    public PriceBuilder createdTimestamp(final Instant createdTimeStamp) {
        this.createdTimestamp = createdTimeStamp;

        return this;
    }

    public PriceBuilder withPriceHierarchy(final PriceHierarchy priceHierarchy) {
        priceHierarchies.add(priceHierarchy);

        return this;
    }

    public PriceBuilder futureCreatedTimestamp() {
        createdTimestamp = futureCreatedTimestamp;

        return this;
    }

    public PriceBuilder pastCreatedTimestamp() {
        createdTimestamp = pastCreatedTimestamp;

        return this;
    }

    public Price build() {
        final Price price = new Price();
        price.setProductId(productId);
        price.setCreatedTimeStamp(createdTimestamp);
        price.setPriceHierarchies(priceHierarchies);

        return price;
    }


}

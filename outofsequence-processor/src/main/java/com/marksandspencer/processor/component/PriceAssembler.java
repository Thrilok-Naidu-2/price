package com.marksandspencer.processor.component;

import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.domain.persistence.PriceInfo;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Component
public class PriceAssembler {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceHelper priceHelper;

	public Price returnPriceWithValidDatesArrangedinSequence(final Price newPrice) {
		List<PriceInfo> newPriceInfo = getPriceInfo(newPrice);
		List<PriceInfo> updatedPriceInfo = priceHelper.arrangeDatesInSequence(newPriceInfo, newPrice.getCreatedTimeStamp());
		Price updatedPrice = createPrice(newPrice, updatedPriceInfo);
		return updatedPrice;
	}

	public Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final Price existingPrice) {
		List<PriceInfo> newPriceInfo = getPriceInfoForNewPrice(newPrice, existingPrice);
		List<PriceInfo> existingPriceInfo = getPriceInfo(existingPrice);
		List<PriceInfo> updatePriceInfo = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);
		Price updatedPrice = createPrice(newPrice, updatePriceInfo);
		return updatedPrice;
	}

	private List<PriceInfo> getPriceInfoForNewPrice(final Price newPrice, final Price existingPrice) {
		List<PriceInfo> newPriceInfo = compareAndUpdateNewPriceStartDate(newPrice, existingPrice);
		return newPriceInfo;
	}

    private List<PriceInfo> getPriceInfo(final Price newPrice) {
        List<PriceInfo> newPriceInfo = compareAndUpdatePriceStartDate(newPrice);
        return newPriceInfo;
    }

	private Price createPrice(final Price newPrice, List<PriceInfo> updatedPriceInfo) {
		Price price = new Price();
		price.setCreatedTimeStamp(newPrice.getCreatedTimeStamp());
		price.setProductId(newPrice.getProductId());
		price.setPriceHierarchies(createPriceHierarchy(updatedPriceInfo, newPrice.getPriceHierarchies().get(0)));
		return price;
	}

	private List<PriceHierarchy> createPriceHierarchy(List<PriceInfo> updatedPriceInfo, final PriceHierarchy newPriceHierarchy) {
		List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
		priceHierarchy.setLevel(newPriceHierarchy.getLevel());
		priceHierarchy.setPriceInfoList(updatedPriceInfo);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private List<PriceInfo> compareAndUpdateNewPriceStartDate(final Price newPrice, final Price existingPrice) {
		List<PriceInfo> newPriceInfoList = new ArrayList<>(newPrice.getPriceHierarchies().get(0).getPriceInfoList());
		PriceInfo priceInfo = newPriceInfoList.get(0);
        List<PriceInfo> existingPriceInfoList = new ArrayList<>(existingPrice.getPriceHierarchies().get(0).getPriceInfoList());
        PriceInfo existingPriceInfo = existingPriceInfoList.get(0);
		LocalDate createdTimestamp = convertInstantToLocalDate(newPrice.getCreatedTimeStamp());
		if(priceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom())) {
            if (priceInfo.getValidFrom().isBefore(createdTimestamp) && priceInfo.getValidTo().isAfter(createdTimestamp)) {
                priceInfo.setValidFrom(createdTimestamp);
            }
        }
		return newPriceInfoList;
	}

    private List<PriceInfo> compareAndUpdatePriceStartDate(final Price newPrice) {
        List<PriceInfo> newPriceInfo = new ArrayList<>(newPrice.getPriceHierarchies().get(0).getPriceInfoList());
        PriceInfo priceInfo = newPriceInfo.get(0);
        LocalDate createdTimestamp = convertInstantToLocalDate(newPrice.getCreatedTimeStamp());
        if (priceInfo.getValidFrom().isBefore(createdTimestamp) && priceInfo.getValidTo().isAfter(createdTimestamp)) {
            priceInfo.setValidFrom(createdTimestamp);
        }
        return newPriceInfo;
    }

	private LocalDate convertInstantToLocalDate(Instant instant) {
		LocalDate localDate = LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
		return localDate;
	}
	
}

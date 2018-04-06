package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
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
import java.util.stream.Collectors;

@Component
public class PriceAssembler {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceHelper priceHelper;

	public Price returnPriceWithValidDatesArrangedinSequence(final Price newPrice, final String messageId) {
		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();
		final LocalDate createdTimeStamp = convertInstantToLocalDate(newPrice.getCreatedTimeStamp());
		priceByUnitOfPriceList.stream()
				.map(this::getFirstPriceInfo)
				.filter(priceInfo -> isPriceInfoWithInaccurateValidFrom(priceInfo, createdTimeStamp))
				.forEach(priceInfo -> priceInfo.setValidFrom(createdTimeStamp));

		final List<PriceByUnitOfPrice> arrangedPriceByUnitOfPriceList = priceByUnitOfPriceList.stream()
				.map(priceByUnitOfPrice -> arrangeDatesInSequence(priceByUnitOfPrice))
				.collect(Collectors.toList());

		Price updatedPrice = createPrice(newPrice, arrangedPriceByUnitOfPriceList, messageId);
		return updatedPrice;
	}

	private PriceByUnitOfPrice arrangeDatesInSequence(final PriceByUnitOfPrice priceByUnitOfPrice) {
		final List<PriceInfo> arrangedPriceInfos = priceHelper.arrangeDatesInSequence(priceByUnitOfPrice.getPriceInfoList());
		return createPriceByUnitOfPrice(priceByUnitOfPrice, arrangedPriceInfos);
	}

	private PriceInfo getFirstPriceInfo(final PriceByUnitOfPrice priceByUnitOfPrice) {
		// temporary information for prices presumably empty due to multicurrency fix
		if (priceByUnitOfPrice.getPriceInfoList() == null || priceByUnitOfPrice.getPriceInfoList().size() == 0) {
			throw new RuntimeException("Price info list is empty");
		}
		return priceByUnitOfPrice.getPriceInfoList().get(0);
	}

	private boolean isPriceInfoWithInaccurateValidFrom(final PriceInfo priceInfo, final LocalDate messageCreatedDate) {
		return priceInfo.getValidFrom().isBefore(messageCreatedDate) && priceInfo.getValidTo().isAfter(messageCreatedDate);
	}

	public Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final Price existingPrice, final String messageId) {
		final LocalDate newPriceCreatedTimeStamp = convertInstantToLocalDate(newPrice.getCreatedTimeStamp());
		final LocalDate existingPriceCreatedTimeStamp = convertInstantToLocalDate(existingPrice.getCreatedTimeStamp());

		newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().stream()
				.map(this::getFirstPriceInfo)
				.filter(priceInfo -> isPriceInfoWithInaccurateValidFrom(priceInfo, newPriceCreatedTimeStamp))
				.forEach(priceInfo -> priceInfo.setValidFrom(newPriceCreatedTimeStamp));

		existingPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().stream()
				.map(this::getFirstPriceInfo)
				.filter(priceInfo -> isPriceInfoWithInaccurateValidFrom(priceInfo, existingPriceCreatedTimeStamp))
				.forEach(priceInfo -> priceInfo.setValidFrom(existingPriceCreatedTimeStamp));

		final List<PriceByUnitOfPrice> newPricesByUnitOfPrice = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();

		final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = existingPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().stream()
				.map(priceByUnitOfPrice -> splitAndMergeDates(priceByUnitOfPrice, newPricesByUnitOfPrice))
				.collect(Collectors.toList());

		Price updatedPrice = createPrice(newPrice, updatedPricesByUnitOfPrice, messageId);
		return updatedPrice;
	}

	private PriceByUnitOfPrice splitAndMergeDates(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByUnitOfPrice> newPricesByUnitOfPrice) {
		final PriceByUnitOfPrice newPriceByUnitOfPrice = filterUnitOfPriceList(existingPriceByUnitOfPrice.getUnitOfPrice(), newPricesByUnitOfPrice);

		final List<PriceInfo> updatedPriceInfoList = priceHelper.splitAndMergeDates(existingPriceByUnitOfPrice.getPriceInfoList(), newPriceByUnitOfPrice.getPriceInfoList());

		return createPriceByUnitOfPrice(existingPriceByUnitOfPrice, updatedPriceInfoList);
	}

	private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceInfo> updatedPriceInfoList) {
		final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
		priceByUnitOfPrice.setUnitOfPrice(existingPriceByUnitOfPrice.getUnitOfPrice());
		priceByUnitOfPrice.setActive(existingPriceByUnitOfPrice.isActive());
		priceByUnitOfPrice.setPriceInfoList(updatedPriceInfoList);

		return priceByUnitOfPrice;
	}

	private PriceByUnitOfPrice filterUnitOfPriceList(final PriceEnums.UnitOfPrice unitOfPrice, final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
		final List<PriceByUnitOfPrice> filterResultList = priceByUnitOfPriceList.stream()
				.filter(priceByUnitOfPrice -> priceByUnitOfPrice.getUnitOfPrice().equals(unitOfPrice))
				.collect(Collectors.toList());

		PriceByUnitOfPrice filterResult = null;

		if (filterResultList.size() > 0) {
			if (filterResultList.size() > 1) {
				logger.warn("More than one price by unit of price found for price creation");
			}
			filterResult = filterResultList.get(0);
		}

		return filterResult;
	}

	private Price createPrice(final Price newPrice, List<PriceByUnitOfPrice> priceByUnitOfPriceList, final String messageId) {
		Price price = new Price();
		price.setCreatedTimeStamp(newPrice.getCreatedTimeStamp());
		price.setProductId(newPrice.getProductId());
		
		final List<PriceByUnitOfPrice> updatedPriceByUnitOfPriceList = new ArrayList<>();
		
		for (PriceByUnitOfPrice priceByUnitOfPrice:priceByUnitOfPriceList) {
			final List<PriceInfo> updatedPriceInfoList = new ArrayList<>();
			for (PriceInfo priceInfo : priceByUnitOfPrice.getPriceInfoList()) {
				priceInfo.setLastUpdated(price.getCreatedTimeStamp());
				priceInfo.setMessageId(messageId);
				updatedPriceInfoList.add(priceInfo);
			}
			priceByUnitOfPrice.setPriceInfoList(updatedPriceInfoList);
			updatedPriceByUnitOfPriceList.add(priceByUnitOfPrice);
		}
		price.setPriceHierarchies(createPriceHierarchy(updatedPriceByUnitOfPriceList, newPrice.getPriceHierarchies().get(0)));
		return price;
	}

	private List<PriceHierarchy> createPriceHierarchy(List<PriceByUnitOfPrice> priceByUnitOfPriceList, final PriceHierarchy newPriceHierarchy) {
		List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
		priceHierarchy.setLevel(newPriceHierarchy.getLevel());
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private LocalDate convertInstantToLocalDate(Instant instant) {
		LocalDate localDate = LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
		return localDate;
	}
	
}

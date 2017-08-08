package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class PriceMessageUpdateHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceRepository priceRepository;

	@Autowired
	private PriceRepositoryImpl priceRepositoryImpl;

	@Autowired
	private PriceHelper priceHelper;

	@Autowired
	private PriceAssembler priceAssembler;

	/*@Autowired
	public PriceMessageUpdateHandler(PriceRepository priceRepository, PriceRepositoryImpl priceRepositoryImpl, PriceHelper priceHelper, PriceAssembler priceAssembler) {
		this.priceRepository = priceRepository;
		this.priceRepositoryImpl = priceRepositoryImpl;
		this.priceHelper = priceHelper;
		this.priceAssembler = priceAssembler;
	}*/

	public void processPrice(List<Price> priceList) {
		final int priceSize = (priceList != null ? priceList.size() : 0);

		logger.info(priceSize + " prices found. Now attempting to save all " + priceSize + " prices found");

		if (priceSize > 0) {
			int index = 1;
			for (Price price: priceList) {
				MDC.put("productID", price.getProductId());
				logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
				processLatestPrices(price);
				index++;
			}
		}
	}

	private void processLatestPrices(final Price newPrice) {
		final Price existingPrice = priceRepository.findByProductId(newPrice.getProductId());
		if (checkPriceIsLatest( newPrice, existingPrice)) {
			this.priceAssembler.setNewPrice(newPrice);
			Price updatedPrice = priceAssembler.returnPriceWithDatesArrangedinSequence();
			if (existingPrice == null) {
				priceRepository.save(updatedPrice);
			} else {
				updateExistingPrice(updatedPrice, existingPrice);
			}
		} else {
			logger.warn("ProductId out of sequence");
		}
	}

	private void updateExistingPrice(final Price updatedPrice, final Price existingPrice) {
		this.priceAssembler.setNewAndExistingPrice(updatedPrice, existingPrice);
		List<PriceHierarchy> priceHierarchies =  priceHelper.filterByHierarchyType(existingPrice, this.priceAssembler.getNewPriceHierarchyType());
		if (priceHierarchies.size() > 0) {
			Price priceWithMergedDates = priceAssembler.returnPriceWithExistingAndNewDatesMerged();
			priceRepositoryImpl.removePriceHierarchy(existingPrice.getProductId(), priceAssembler.getExistingPriceHierarchyType());
			priceRepositoryImpl.updateHierarchy(priceWithMergedDates);
		} else {
			priceRepositoryImpl.updateHierarchy(updatedPrice);
		}
	}

	private boolean checkPriceIsLatest(final Price newPrice, final Price existingPrice) {
		if (existingPrice == null) {
			return true;
		}
		final LocalDateTime latestPriceCreatedTimeStamp = newPrice.getCreatedTimeStamp();
		final LocalDateTime existingPriceCreationTimestamp = existingPrice.getCreatedTimeStamp();
		return existingPriceCreationTimestamp == null || (latestPriceCreatedTimeStamp != null && latestPriceCreatedTimeStamp.isAfter(existingPriceCreationTimestamp));
	}
}

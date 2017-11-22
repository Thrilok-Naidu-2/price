package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PriceAssembler {

	private Price newPrice;

	private Price existingPrice;

	private List<PriceHierarchy> newPriceHierarchy;

	private  List<PriceInfo> newPriceInfo;

	private String newNodeId;

	private String existingNodeId;

	private String newLevel;

	private String existingLevel;

	private List<PriceHierarchy> existingPriceHierarchy;

	private  List<PriceInfo> existingPriceInfo;

	@Autowired
	private PriceHelper priceHelper;


	public void setNewPrice(final Price newPrice) {
		this.newPrice = newPrice;
		this.setNewPriceAttributes(newPrice.getPriceHierarchies());
	}

	private void setNewPriceAttributes(final List<PriceHierarchy> newPriceHierarchy) {
		this.newPriceHierarchy = newPriceHierarchy;
		this.setNewPriceHierarchyAttributes(newPriceHierarchy.get(0));
	}

	private void setNewPriceHierarchyAttributes(final PriceHierarchy newPriceHierarchy) {
		this.newNodeId = newPriceHierarchy.getNodeId();
		this.newLevel = newPriceHierarchy.getLevel();
		this.newPriceInfo =  Collections.unmodifiableList(newPriceHierarchy.getPriceInfoList());
	}

	public void setNewAndExistingPrice(final Price newPrice, final Price existingPrice) {
		this.newPrice = newPrice;
		this.existingPrice = existingPrice;
		this.setNewPriceAttributes(newPrice.getPriceHierarchies());
		this.setExistingPriceAttributes(existingPrice.getPriceHierarchies());
	}

	private void setExistingPriceAttributes(final List<PriceHierarchy> existingPriceHierarchy) {
		this.existingPriceHierarchy = existingPriceHierarchy;
		List<PriceHierarchy> filteredPriceHierarchy = priceHelper.filterByNodeId(existingPrice, newNodeId);
		if (filteredPriceHierarchy != null && filteredPriceHierarchy.size() > 0 ) {
			this.setExistingPriceHierarchyAttributes(filteredPriceHierarchy.get(0));
		}
	}

	private void setExistingPriceHierarchyAttributes(final PriceHierarchy existingPriceHierarchy) {
		this.existingNodeId = existingPriceHierarchy.getNodeId();
		this.existingLevel = existingPriceHierarchy.getLevel();
		this.existingPriceInfo = Collections.unmodifiableList(existingPriceHierarchy.getPriceInfoList());
	}

	private List<PriceHierarchy> createPriceHierarchy(List<PriceInfo> updatedPriceInfo) {
		List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(newNodeId);
		priceHierarchy.setLevel(newLevel);
		priceHierarchy.setPriceInfoList(updatedPriceInfo);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	public Price returnPriceWithValidDatesArrangedinSequence() {
		Price price = new Price();
		price.setCreatedTimeStamp(newPrice.getCreatedTimeStamp());
		price.setProductId(newPrice.getProductId());
		priceHelper.setCreatedTimestamp(newPrice.getCreatedTimeStamp());
		List<PriceInfo> updatedPriceInfo = priceHelper.filterPastDatesAndArrangeDatesInSequence(newPriceInfo);
		price.setPriceHierarchies(createPriceHierarchy(updatedPriceInfo));
		return price;
	}

	public Price returnPriceWithExistingAndNewDatesMerged() {
		Price price = new Price();
		price.setCreatedTimeStamp(newPrice.getCreatedTimeStamp());
		price.setProductId(newPrice.getProductId());
		priceHelper.setCreatedTimestamp(newPrice.getCreatedTimeStamp());
		List<PriceInfo> updatePriceInfo = priceHelper.splitAndMergeDates(existingPriceInfo, newPriceInfo);
		price.setPriceHierarchies(createPriceHierarchy(updatePriceInfo));
		return price;
	}



	public String getNewNodeId() {
		return newNodeId;
	}

	public String getExistingNodeId() {
		return existingNodeId;
	}

}

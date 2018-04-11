package com.marksandspencer.price.mapper;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;

import java.util.ArrayList;
import java.util.List;

public class PriceMapper {

	public static com.marksandspencer.price.domain.mapper.objects.Price mapPrice(Price price) {

		com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = new com.marksandspencer.price.domain.mapper.objects.Price();
		List<com.marksandspencer.price.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

		price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(PriceMapper.mapPriceHierarchy(priceHierarchy)));
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


		return mappedPrice;

	}

	private static com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mapPriceHierarchy(PriceHierarchy priceHierarchy) {
		com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mappedPriceHierarchy = new com.marksandspencer.price.domain.mapper.objects.PriceHierarchy();

		mappedPriceHierarchy.setLevel(priceHierarchy.getLevel());
		mappedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());

		List<com.marksandspencer.price.domain.mapper.objects.PriceInfo> mappedPriceInfoList = new ArrayList<>();
		priceHierarchy.getPriceByUnitOfPriceList().forEach( (priceByUnitOfPrice) -> priceByUnitOfPrice.getPriceInfoList().forEach(priceInfo -> mappedPriceInfoList.add(mapPriceInfo(priceInfo, priceByUnitOfPrice.getUnitOfPrice()))));
		mappedPriceHierarchy.setPriceInfoList(mappedPriceInfoList);

		return mappedPriceHierarchy;
	}

	private static com.marksandspencer.price.domain.mapper.objects.PriceInfo mapPriceInfo(PriceInfo priceInfo, PriceEnums.UnitOfPrice unitOfPrice) {

		com.marksandspencer.price.domain.mapper.objects.PriceInfo mappedPriceInfo = new com.marksandspencer.price.domain.mapper.objects.PriceInfo();

		mappedPriceInfo.setConditionType(priceInfo.getConditionType());
		mappedPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
		mappedPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
		mappedPriceInfo.setValidFrom(priceInfo.getValidFrom());
		mappedPriceInfo.setValidTo(priceInfo.getValidTo());
		mappedPriceInfo.setPriceByCurrency(priceInfo.getPriceByCurrency());
		mappedPriceInfo.setUnitOfPrice(unitOfPrice);

		return mappedPriceInfo;
	}

}

package com.marksandspencer.dataextract.mapper;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;

import java.util.ArrayList;
import java.util.List;


/*Need to be refactored to return a single method based on price type .

Also to consider using common mapper across webservice and dataextract modules.

 */
public class PriceMapper {

	public static com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mapRetailPrice(Price price) {

		com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = new com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice();
		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

		price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(PriceMapper.mapPriceHierarchy(priceHierarchy)));
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


		return mappedPrice;

	}


	public static com.marksandspencer.dataextract.domain.mapper.objects.Price mapPrice(Price price) {

		com.marksandspencer.dataextract.domain.mapper.objects.Price mappedPrice = new com.marksandspencer.dataextract.domain.mapper.objects.Price();
		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

		price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(mapPriceHierarchy(priceHierarchy)));
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


		return mappedPrice;

	}


	public static com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mapWholesalePrice(Price price) {

		com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = new com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice();
		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

		price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(mapPriceHierarchy(priceHierarchy)));
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


		return mappedPrice;

	}

	private static com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy mapPriceHierarchy(PriceHierarchy priceHierarchy) {
		com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy mappedPriceHierarchy = new com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy();

		mappedPriceHierarchy.setLevel(priceHierarchy.getLevel());
		mappedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());

		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo> mappedPriceInfoList = new ArrayList<>();
		priceHierarchy.getPriceByUnitOfPriceList().forEach((priceByUnitOfPrice) -> priceByUnitOfPrice.getPriceInfoList().forEach(priceInfo -> mappedPriceInfoList.add(mapPriceInfo(priceInfo, priceByUnitOfPrice.getUnitOfPrice()))));
		mappedPriceHierarchy.setPriceInfoList(mappedPriceInfoList);

		return mappedPriceHierarchy;
	}

	private static com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo mapPriceInfo(PriceInfo priceInfo, PriceEnums.UnitOfPrice unitOfPrice) {

		com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo mappedPriceInfo = new com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo();

		mappedPriceInfo.setConditionType(priceInfo.getConditionType());
		mappedPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
		mappedPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
		mappedPriceInfo.setValidFrom(priceInfo.getValidFrom());
		mappedPriceInfo.setValidTo(priceInfo.getValidTo());
		mappedPriceInfo.setPriceByCurrency(priceInfo.getPriceByCurrencyList());
		mappedPriceInfo.setUnitOfPrice(unitOfPrice);

		return mappedPriceInfo;
	}

}

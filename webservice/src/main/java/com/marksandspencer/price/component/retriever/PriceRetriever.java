package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.wholesaleprice.WholesalePrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.utility.CommonUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public abstract class PriceRetriever {

    protected PriceRepository repository;

    protected WholesalePriceRepository wholesalePriceRepository;

    protected PriceHelper priceHelper;

    protected PriceRetrieverFactory priceRetrieverFactory;

    protected boolean shouldGetParentHierarchyPrices;

    public Price getPrice(final String productId, final String nodeId) {
        final String mappedNodeId = requiresMappedNodeId() ? getMappedNodeId(nodeId) : nodeId;
        final Price price = repository.findByProductIdAndNodeId(productId, mappedNodeId);
        Price filteredPrice = null;
        if (isAvailablePrice(price)) {
            filteredPrice = priceHelper.filterPriceByNodeId(price, mappedNodeId);
        } else if (shouldGetParentHierarchyPrices) {
            filteredPrice = getParentHierarchyLevelPrice(productId, nodeId);
        }
        return filteredPrice;
    }

    public List<Price> getPrices(final List<String> productIds, final String nodeId) {
        final String mappedNodeId = requiresMappedNodeId() ? getMappedNodeId(nodeId) : nodeId;
        final List<Price> priceList = repository.findByProductIdInAndNodeId(productIds, mappedNodeId);
        final List<Price> filteredPriceList = priceHelper.filterPricesByNodeId(priceList, mappedNodeId);
        if (!CommonUtils.areListsWithEqualSize(productIds, filteredPriceList) && shouldGetParentHierarchyPrices) {
            final List<Price> parentHierarchyPrices = getParentHierarchyPricesForProductIdsWithoutPrice(productIds, nodeId, filteredPriceList);
            filteredPriceList.addAll(parentHierarchyPrices);
        }
        return filteredPriceList;
    }

    protected abstract boolean requiresMappedNodeId();

    protected abstract String getMappedNodeId(final String nodeId);

    protected abstract PriceEnums.Level getLevel();

    private PriceRetriever getParentHierarchyLevelPriceRetriever() {
        final PriceEnums.Level level = getLevel();
        return priceRetrieverFactory.getParentLevelPriceRetriever(level);
    }

    private Price getParentHierarchyLevelPrice(final String productId, final String nodeId) {
        Price price = null;
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        if (parentHierarchyPriceRetriever != null) {
            final String mappedNodeId = parentHierarchyPriceRetriever.getMappedNodeId(nodeId);
            price = parentHierarchyPriceRetriever.getPrice(productId, mappedNodeId);
        }
        return price;
    }

    private List<Price> getParentHierarchyPricesForProductIdsWithoutPrice(final List productIds, final String nodeId, final List<Price> priceList) {
        final List<String> productIdsWithPrices = priceList.stream().map(price -> price.getProductId()).collect(Collectors.toList());
        final List<String> productIdsWithoutPrices = CommonUtils.filterElementsFromList(productIds, productIdsWithPrices);
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        List<Price> parentHierarchyPriceList = new ArrayList<>();
        if (parentHierarchyPriceRetriever != null) {
            final String mappedNodeId = parentHierarchyPriceRetriever.getMappedNodeId(nodeId);
            parentHierarchyPriceList = parentHierarchyPriceRetriever.getPrices(productIdsWithoutPrices, mappedNodeId);
        }
        return parentHierarchyPriceList;
    }

    private boolean isAvailablePrice(final Price price) {
        return price != null;
    }

    // wholesale price code

    public WholesalePrice getWholesalePrice(final String productId, final String nodeId) {
        final String mappedNodeId = requiresMappedNodeId() ? getMappedNodeId(nodeId) : nodeId;
        final WholesalePrice wholesalePrice = wholesalePriceRepository.findByProductIdAndNodeId(productId, mappedNodeId);
        WholesalePrice filteredPrice = null;
        if (isAvailableWholesalePrice(wholesalePrice)) {
            filteredPrice = priceHelper.filterWholesalePriceByNodeId(wholesalePrice, mappedNodeId);
        } else if (shouldGetParentHierarchyPrices) {
            filteredPrice = getParentHierarchyLevelPriceForWholeSalePrice(productId, nodeId);
        }
        return filteredPrice;
    }

    private boolean isAvailableWholesalePrice(final WholesalePrice wholesalePrice) {
        return wholesalePrice != null;
    }

    private WholesalePrice getParentHierarchyLevelPriceForWholeSalePrice(final String productId, final String nodeId) {
        WholesalePrice price = null;
        final PriceRetriever parentHierarchyPriceRetriever = getParentHierarchyLevelPriceRetriever();
        if (parentHierarchyPriceRetriever != null) {
            final String mappedNodeId = parentHierarchyPriceRetriever.getMappedNodeId(nodeId);
            price = parentHierarchyPriceRetriever.getWholesalePrice(productId, mappedNodeId);
        }
        return price;
    }
}

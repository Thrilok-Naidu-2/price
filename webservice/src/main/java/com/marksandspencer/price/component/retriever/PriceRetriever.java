package com.marksandspencer.price.component.retriever;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.utility.CommonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public abstract class PriceRetriever {

    @Autowired
    private PriceRepository repository;

    @Autowired
    protected PriceHelper priceHelper;

    @Autowired
    protected PriceRetrieverFactory priceRetrieverFactory;

    public Price getPrice(final String productId, final String nodeId) {
        final String mappedNodeId = getMappedNodeId(nodeId);
        final Price price = repository.findByProductIdAndNodeId(productId, mappedNodeId);
        return isAvailablePrice(price) ? priceHelper.filterPriceByNodeId(price, mappedNodeId) : getParentHierarchyLevelPrice(productId, nodeId);
    }

    private boolean isAvailablePrice(final Price price) {
        return price != null;
    }

    public List<Price> getPrices(final List<String> productIds, final String nodeId) {
        final String mappedNodeId = getMappedNodeId(nodeId);
        final List<Price> priceList = repository.findByProductIdInAndNodeId(productIds, mappedNodeId);
        final List<Price> filteredPriceList = priceHelper.filterPricesByNodeId(priceList, mappedNodeId);
        if (!CommonUtils.areListsWithEqualSize(productIds, priceList)) {
            final List<Price> parentHierarchyPrices = getParentHierarchyPricesForProductIdsWithoutPrice(productIds, nodeId, filteredPriceList);
            priceList.addAll(parentHierarchyPrices);
        }
        return priceList;
    }

    private List<Price> getParentHierarchyPricesForProductIdsWithoutPrice(final List productIds, final String nodeId, final List<Price> priceList) {
        final List<String> productIdsWithPrices = priceList.stream().map(price -> price.getProductId()).collect(Collectors.toList());
        final List<String> productIdsWithoutPrices = CommonUtils.filterElementsFromList(productIds, productIdsWithPrices);
        final List<Price> parentLevelPrices = getParentHierarchyLevelPriceRetriever().getPrices(productIdsWithoutPrices, nodeId);
        return parentLevelPrices;
    }

    protected abstract String getMappedNodeId(final String nodeId);

    protected abstract PriceEnums.Level getLevel();

    private PriceRetriever getParentHierarchyLevelPriceRetriever() {
        final PriceEnums.Level level = getLevel();
        return priceRetrieverFactory.getParentLevelPriceRetriever(level);
    }

    private Price getParentHierarchyLevelPrice(final String productId, final String nodeId) {
        return getParentHierarchyLevelPriceRetriever().getPrice(productId, nodeId);
    }

}

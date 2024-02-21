package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.response.MessageResponse;
import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.AdminPriceRepositoryImpl;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.AdminPriceService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminPriceServiceImpl implements AdminPriceService {

    private final PriceRepository priceRepository;

    private final AdminPriceRepositoryImpl adminPriceRepositoryImpl;

    private String errorMsg = " could not be found.";

    @Override
    public AdminPrice getAdminPriceByProductId(final String productId) {
        final Price price = getPriceByProductId(productId);
        final AdminPrice adminPrice = price.getAdminPrice();
        if (adminPrice == null) {
            throw new NoPriceFoundException("Admin price for product with ID " + productId + errorMsg);
        }
        return adminPrice;
    }

    public AdminPriceServiceImpl(final PriceRepository priceRepository, final AdminPriceRepositoryImpl adminPriceRepositoryImpl) {
        this.priceRepository = priceRepository;
        this.adminPriceRepositoryImpl = adminPriceRepositoryImpl;
    }

    @Override
    public MessageResponse updateLabelType(final String productId, final String labelType) {
        if (priceRepository.findByProductId(productId) == null) {
            throw new NoPriceFoundException("Product with id " + productId + errorMsg);
        }
        //List<ProductAdminPriceLabel> productAdminPriceLabelList = createProductAdminPriceLabelList(productId, labelType);
        if (AdminPrice.LabelType.fromValue(labelType) == null) {
            throw new IllegalArgumentException(labelType + " is not a supported label type.");
        }
        adminPriceRepositoryImpl.updateAdminPrice(productId, labelType);
        return new MessageResponse("The label type of product with ID " + productId + " has successfully been updated to " + labelType);
    }

    public List<ProductAdminPriceLabel> createProductAdminPriceLabelList(final String productId, final String labelType) {
        ProductAdminPriceLabel productAdminPriceLabel = new ProductAdminPriceLabel(productId, labelType);

        List<ProductAdminPriceLabel> productAdminPriceLabelList = new ArrayList<>();
        productAdminPriceLabelList.add(productAdminPriceLabel);
        return productAdminPriceLabelList;
    }


    private RetailPrice getPriceByProductId(final String productId) {
        final RetailPrice price = priceRepository.findByProductId(productId);
        if (price == null) {
            throw new NoPriceFoundException("Product with id " + productId + errorMsg);
        }
        return price;
    }

    private void initializeAdminPriceToPrice(final Price price) {
        AdminPrice adminPrice = price.getAdminPrice();
        if (adminPrice == null) {
            adminPrice = new AdminPrice();
            price.setAdminPrice(adminPrice);
        }
    }

}

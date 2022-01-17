//package com.marksandspencer.price.component;
//
//import com.marksandspencer.price.domain.wrappers.request.ProductAdminPriceLabel;
//import com.marksandspencer.price.handler.AdminPriceLabelUpdateEventHandler;
//
//import java.util.List;
//import java.util.concurrent.Callable;
//
//
//public class KafkaCaller implements Callable {
//
//    private List<ProductAdminPriceLabel> productAdminPriceLabel;
//
//    private final AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler;
//
//    public KafkaCaller(List<ProductAdminPriceLabel> productAdminPriceLabel, AdminPriceLabelUpdateEventHandler adminPriceLabelUpdateEventHandler) {
//        this.productAdminPriceLabel = productAdminPriceLabel;
//        this.adminPriceLabelUpdateEventHandler = adminPriceLabelUpdateEventHandler;
//    }
//
//    @Override
//    public Object call() throws Exception {
//        adminPriceLabelUpdateEventHandler.sendEventMessage(productAdminPriceLabel);
//        return "Success";
//    }
//}

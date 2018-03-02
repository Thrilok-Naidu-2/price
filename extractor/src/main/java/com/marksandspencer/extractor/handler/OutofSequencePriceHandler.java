package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class OutofSequencePriceHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PriceAssembler priceAssembler;

    @Autowired
    private PriceHelper priceHelper;

    @Autowired
    private PriceRepositoryImpl priceRepositoryImpl;


    public void processPrice(Price existingPrice, Price newPrice){

        Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice);

        updateExistingPrice(updatedNewPrice, existingPrice);

    }

    private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice) {
        List<PriceHierarchy> priceHierarchies =  priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
        if (priceHierarchies.size() > 0) {
            Price priceWithMergedDates = returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, existingPrice);
            //logger.info("priceWithMergedDates : " + priceWithMergedDates);

            priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), priceHierarchies.get(0).getNodeId());
            priceRepositoryImpl.updateHierarchy(priceWithMergedDates);
        } else {
            priceRepositoryImpl.updateHierarchy(updatedNewPrice);
        }
        logger.info("Price Updated Successfully");
    }


    private Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final Price existingPrice) {
        List<PriceInfo> newPriceInfo = getPriceInfo(newPrice);
        List<PriceInfo> existingPriceInfo = getPriceInfo(existingPrice);
        List<PriceInfo> updatePriceInfo = splitAndMergeDates(existingPriceInfo, newPriceInfo);
        Price updatedPrice = createPrice(newPrice, updatePriceInfo, existingPrice);
        return updatedPrice;
    }

    private List<PriceInfo> getPriceInfo(final Price newPrice) {
        List<PriceInfo> newPriceInfo = compareAndUpdateNewPriceStartDate(newPrice);
        return newPriceInfo;
    }

    private List<PriceInfo> compareAndUpdateNewPriceStartDate(final Price newPrice) {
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

    private List<PriceInfo> splitAndMergeDates(final List<PriceInfo> existingPricePriceInfoList, final List<PriceInfo> newPriceInfoList) {
        List<PriceInfo> priceInfoList = new ArrayList<>();
        priceInfoList.addAll(newPriceInfoList);
        boolean status = true;
        final PriceInfo newPriceInfo = newPriceInfoList.get(0);
        List<PriceInfo> pastDatesList = new ArrayList<>();
        List<PriceInfo> futureDatesList = new ArrayList<>();

        for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
            if (existingPriceInfo.getCreationDate().isBefore(newPriceInfo.getCreationDate())) {
                pastDatesList.add(existingPriceInfo);
            } else {
                futureDatesList.add(existingPriceInfo);
            }

            //TODO will there be 24, 22 another 24???
        }

        for (PriceInfo existingPriceInfo : pastDatesList) {

            if (isDateMatchingDate(newPriceInfo, existingPriceInfo))  break;
            if (status) {
                if (checkNewPriceStartDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
                    existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                    status = false;
                }
                priceInfoList.add(existingPriceInfo);
            }
        }
        List<PriceInfo> updatedPriceInfo = new ArrayList<>();

        PriceInfo futurePriceInfo = futureDatesList.get(0);
        for (PriceInfo priceInfo : priceInfoList) {
            if(priceInfo.getValidFrom().isBefore(convertInstantToLocalDate(futurePriceInfo.getCreationDate())))
            {
                updatedPriceInfo.add(priceInfo);
            }

        }
        updatedPriceInfo.addAll(futureDatesList);
        Collections.sort(updatedPriceInfo, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        return updatedPriceInfo;
    }

    private Price createPrice(final Price newPrice, List<PriceInfo> updatedPriceInfo, final Price existingPrice) {
        Price price = new Price();
        price.setCreatedTimeStamp(existingPrice.getCreatedTimeStamp());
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

    private boolean isDateMatchingDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
        return newPriceInfo.getValidFrom().isEqual(existingPriceInfo.getValidFrom());
    }

    private boolean checkNewPriceStartDateIsBetweenExistingPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
        return (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo()));
    }
}

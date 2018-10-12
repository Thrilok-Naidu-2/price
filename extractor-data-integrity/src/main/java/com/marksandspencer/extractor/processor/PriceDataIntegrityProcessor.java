package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.PriceQueryResultSet;
import com.marksandspencer.extractor.repository.PriceRepository;

import com.marksandspencer.extractor.repository.WholeSalePriceRepository;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Qualifier("PriceDataIntegrityProcessor")
public class PriceDataIntegrityProcessor implements DataIntegrityProcessor {

    @Autowired
    PriceRepository priceRepository;


    @Autowired
    WholeSalePriceRepository wholeSalePriceRepository;


    public PriceDataIntegrityProcessor(final PriceRepository priceRepository , final WholeSalePriceRepository wholeSalePriceRepository) {
        this.priceRepository = priceRepository;
        this.wholeSalePriceRepository = wholeSalePriceRepository;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public DataIntegrityResult getDataIntegrityResult(I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        final I0882Message.MdArticleStats articleStatus = mdInterface.getMdArticleStatus();
        reconcileIDocDetails(mdInterface, startTime, endTime, dataIntegrityResult);
        return dataIntegrityResult;
    }

    private void reconcileIDocDetails(final I0882Message.MdInterface mdInterface , Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {
        List<String> iDocsPresentInSapNotInMongo = new ArrayList<>();
        List<String> iDocsPresentInMongoNotInSap = new ArrayList<>();

        List<String> iDocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        iDocsListFromSap.sort(null);
        List<PriceQueryResultSet> priceQueryResultSetList = new ArrayList<>();
        if ( mdInterface.getInterfaceName().equals(InterfaceType.I0165.value()) || mdInterface.getInterfaceName().equals(InterfaceType.I0020.value())) {
            priceQueryResultSetList = priceRepository.getPriceDataUpdatedBetweenDates(startTime, endTime);
        } else if ( mdInterface.getInterfaceName().equals(InterfaceType.I0036.value())) {
            priceQueryResultSetList = wholeSalePriceRepository.getPriceDataUpdatedBetweenDates(startTime, endTime);
        }
        if ( ! priceQueryResultSetList.isEmpty()) {
            List<String> iDocsListFromMongo  = priceQueryResultSetList.stream().map(item -> item.getIdocNumber()).filter(value -> value != null).distinct().collect(Collectors.toList());
            if ( iDocsListFromMongo.size() != 0 ) {
                iDocsListFromMongo.sort(null);
                DataReconciliationHelper.compareSortedLists(iDocsListFromSap, iDocsListFromMongo, iDocsPresentInSapNotInMongo, iDocsPresentInMongoNotInSap);
                dataIntegrityResult.setiDocCountInMongo(iDocsListFromMongo.size());
            }

        } else {
            dataIntegrityResult.setiDocCountInMongo(0);
        }


        dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));
        dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).collect(Collectors.toList()));
        dataIntegrityResult.setPrcDircCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceDirectCount()));
        dataIntegrityResult.setPriceModifiedCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getPriceModifiedCount()));
        dataIntegrityResult.setSiteNumInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getPricingSiteNum()).collect(Collectors.toList()));
        dataIntegrityResult.setChangeIndicatorInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getChangeIndicator()).collect(Collectors.toList()));
        dataIntegrityResult.setConditionTypeInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getConditionType()).collect(Collectors.toList()));
        dataIntegrityResult.setUomInSap(mdInterface.getMdPriceStatusList().stream().map(item -> item.getUom()).collect(Collectors.toList()));
        dataIntegrityResult.setPriceDataSavedInDb(priceQueryResultSetList);
        dataIntegrityResult.setAdditionalIDocsInMongo(iDocsPresentInMongoNotInSap);
        dataIntegrityResult.setAdditionalIDocsInSap(iDocsPresentInSapNotInMongo);
    }




}

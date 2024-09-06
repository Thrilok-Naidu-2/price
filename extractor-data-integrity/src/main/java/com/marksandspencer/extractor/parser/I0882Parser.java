package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.exception.PriceExtractorException;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.helper.price.DataReconciliationHelper;
import com.marksandspencer.helper.price.ParserUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


@Component
public class I0882Parser {

    public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";

    private static final String LOGGING_FIELD_START_TIME = "startTime";

    private static final String LOGGING_FIELD_END_TIME = "endTime";

    private static final String INTERFACE_TYPE = "interfaceType";

    private static final String CORRELATIONID = "correlationid";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CommonUtils commonUtils;

    @Value("${price.manifest.shouldProcessXmlMessages}")
    private boolean shouldProcessXmlMessages;

    @Value("${price.dataintegrity.shouldEnableEventStreamRecon:false}")
    private boolean shouldEnableEventStreamRecon;

    @Autowired
    @Qualifier("PriceDataIntegrityProcessor")
    DataIntegrityProcessor priceDataIntegrityProcessor;

    private Instant getLastUpdatedSource(final I0882Message i0882Message) {
        String createdAt = i0882Message.getHeader() != null ? i0882Message.getHeader().getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
    }

    private String getSourceTransactionId(final I0882Message i0882Message, final I0882Message.MdInterface mdInterface) {
        String idocNum = ParserUtils.getMessageIDocNumber(i0882Message);
        String sourceTransactionId = mdInterface.getiDocType() + "_" + idocNum;
        return sourceTransactionId;
    }

    /**
     * The DataIntegrityResult will be parsed using I0882Message.
     */
    public List<DataIntegrityResult> parseMessageToDataIntegrityResult(final I0882Message message) throws PriceExtractorException {
        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
        try {
            final I0882Message.MdHeader mdHeader = ParserUtils.getMdHeaderFromI0882Message(message);
            if (null == mdHeader) {
                throw new PriceExtractorException(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY);
            }
            if (!DataIntegrityConstants.ES_FRANCHISE_NAME.equals(mdHeader.getFranchiseName())) {
                throw new PriceExtractorException(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID);
            }
            Instant startTime = DataReconciliationHelper.getInstantForDateTime(mdHeader.getStartTime(), DATETIME_PATTERN);
            Instant endTime = DataReconciliationHelper.getInstantForDateTime(mdHeader.getEndTime(), DATETIME_PATTERN);
            Duration duration = Duration.between(startTime, endTime);
            if (duration.toMillis() < 0 || duration.toDays() > DataIntegrityConstants.MAX_NO_OF_DAYS_FOR_IGNORING) {
                throw new PriceExtractorException(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
            }

            if (!CollectionUtils.isEmpty(mdHeader.getMdInterfaces())) {
                mdHeader.getMdInterfaces().forEach(mdInterface -> dataIntegrityResults.add(parseInterfaceToDataIntegrityResult(message, mdInterface, startTime, endTime)));
            } else {
                throw new PriceExtractorException(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY);
            }
            return dataIntegrityResults;
        } catch (Exception e) {
            throw e;
        }
    }

    private DataIntegrityResult parseInterfaceToDataIntegrityResult(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {
        DataIntegrityResult dataIntegrityResult = null;
        String sourceTransactionId = getSourceTransactionId(message, mdInterface);
        try {
            if (InterfaceType.I0020.value().equals(mdInterface.getInterfaceName())
                    || (InterfaceType.I0165.value().equals(mdInterface.getInterfaceName())) || (InterfaceType.I0036.value().equals(mdInterface.getInterfaceName()))) {
                MDC.put(CORRELATIONID, message.getHeader().getCorrelationId());
                dataIntegrityResult = shouldProcessXmlMessages ? priceDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime) : priceDataIntegrityProcessor.getDataIntegrityJsonResult(mdInterface, startTime, endTime);
                MDC.put(LOGGING_FIELD_START_TIME, startTime.toString());
                MDC.put(LOGGING_FIELD_END_TIME, endTime.toString().toString());
                MDC.put(INTERFACE_TYPE, mdInterface.getInterfaceName());
                dataIntegrityResult.setSourceTransactionId(sourceTransactionId);
                dataIntegrityResult.setInterfaceType(InterfaceType.fromValue(mdInterface.getInterfaceName()));
                dataIntegrityResult.setStartTime(startTime);
                dataIntegrityResult.setEndTime(endTime);
                dataIntegrityResult.setLastUpdated(Instant.now());
                dataIntegrityResult.setLastUpdatedSource(getLastUpdatedSource(message));
                dataIntegrityResult.setOffset(MDC.get("offset"));
                if (!CollectionUtils.isEmpty(dataIntegrityResult.getMissingIdocsInEs())) {
                    logger.warn("Missing Price IDocs: {}", sourceTransactionId);
                }
                if (shouldEnableEventStreamRecon && !CollectionUtils.isEmpty(dataIntegrityResult.getMissingEventsinEs())) {
                    logger.warn("Missing Price Events : {}", sourceTransactionId);
                }
                logger.info("DataIntegrityResult Created");
            } else {
                //do not save if interfacetype is not of Price, i.e. (I0020,I0165,I0036)
                logger.warn("Ignoring message as interface type is not valid for price, {}", mdInterface.getInterfaceName());
            }

        } catch (Exception e) {
            logger.error("Exception occured while processing Idoc {} {}", sourceTransactionId, e);
        } finally {
            MDC.remove(LOGGING_FIELD_START_TIME);
            MDC.remove(LOGGING_FIELD_END_TIME);
            MDC.remove(INTERFACE_TYPE);
        }
        return dataIntegrityResult;
    }


    public I0882Parser(final CommonUtils commonUtils, final DataIntegrityProcessor priceDataIntegrityProcessor) {
        this.commonUtils = commonUtils;
        this.priceDataIntegrityProcessor = priceDataIntegrityProcessor;
    }

}
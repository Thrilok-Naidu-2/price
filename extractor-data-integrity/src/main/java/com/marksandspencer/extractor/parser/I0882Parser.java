package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;

import com.marksandspencer.helper.price.DataReconciliationHelper;
import com.marksandspencer.helper.price.ParserUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private CommonUtils commonUtils;


	@Autowired
	@Qualifier("PriceDataIntegrityProcessor")
	DataIntegrityProcessor priceDataIntegrityProcessor;

	private Instant getLastUpdatedSource(final I0882Message i0882Message) {
		String createdAt = i0882Message.getHeader() != null ? i0882Message.getHeader().getCreatedAt() : null;
		return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedAt", Instant.class);
	}

	private String getSourceTransactionId(final I0882Message i0882Message, final I0882Message.MdInterface mdInterface) {
		String iDocNum = ParserUtils.getMessageIDocNumber(i0882Message);
		String sourceTransactionId = mdInterface.getiDocType() + "_" + iDocNum;
		return sourceTransactionId;
	}

	/**
	 * The DataIntegrityResult will be parsed using I0882Message.
	 */
	public List<DataIntegrityResult> parseMessageToDataIntegrityResult(final I0882Message message) throws Exception {
		List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();
		try {
			final I0882Message.MdHeader mdHeader = ParserUtils.getMdHeaderFromI0882Message(message);
			if (null == mdHeader) {
				throw new Exception(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY);
			}
			if (!DataIntegrityConstants.ES_FRANCHISE_NAME.equals(mdHeader.getFranchiseName())) {
				throw new Exception(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID);
			}
			Instant startTime = DataReconciliationHelper.getInstantForDateTime(mdHeader.getStartTime(), DATETIME_PATTERN);
			Instant endTime = DataReconciliationHelper.getInstantForDateTime(mdHeader.getEndTime(), DATETIME_PATTERN);
			Duration duration = Duration.between(startTime, endTime);
			if (duration.toMillis() < 0 || duration.toDays() > DataIntegrityConstants.MAX_NO_OF_DAYS_FOR_IGNORING) {
				throw new Exception(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
			}

			if (!CollectionUtils.isEmpty(mdHeader.getMdInterfaces())) {
				mdHeader.getMdInterfaces().forEach(mdInterface -> dataIntegrityResults.add(parseInterfaceToDataIntegrityResult(message, mdInterface, startTime, endTime)));
			} else {
				throw new Exception(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY);
			}
			return dataIntegrityResults;
		} catch (Exception e) {
			throw e;
		}
	}

	private DataIntegrityResult parseInterfaceToDataIntegrityResult(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {
		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		String sourceTransactionId = getSourceTransactionId(message, mdInterface);
		try {
			if (InterfaceType.I0016.value().equals(mdInterface.getInterfaceName())) {
				// below method will run db queries and compare mongo content and sap message content and share the differences
				//dataIntegrityResult = productDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);
			} else if ((InterfaceType.I0020.value().equals(mdInterface.getInterfaceName()))) {
				dataIntegrityResult = priceDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);
			}
			//Save basic parsed data
			dataIntegrityResult.setSourceTransactionId(sourceTransactionId);
			dataIntegrityResult.setInterfaceType(InterfaceType.fromValue(mdInterface.getInterfaceName()));
			dataIntegrityResult.setStartTime(startTime);
			dataIntegrityResult.setEndTime(endTime);
			dataIntegrityResult.setLastUpdatedSource(getLastUpdatedSource(message));
			dataIntegrityResult.setOffset(MDC.get("offset"));
			putDataIntegrityResultFieldsToMdc(dataIntegrityResult);
			logger.info("DataIntegrityResult Created");
			removeDataIntegrityResultFieldsMdc();
		} catch (Exception e) {
			logger.error("Exception occured while processing Idoc " + sourceTransactionId + e);
			throw e;
		} finally {
			MDC.remove(LOGGING_FIELD_START_TIME);
			MDC.remove(LOGGING_FIELD_END_TIME);
			MDC.remove(INTERFACE_TYPE);
		}
		return dataIntegrityResult;
	}

	private void removeDataIntegrityResultFieldsMdc() {
		MDC.remove(LOGGING_FIELD_START_TIME);
		MDC.remove(LOGGING_FIELD_END_TIME);
		MDC.remove(INTERFACE_TYPE);
		MDC.remove("iDocCountInMongo");
		MDC.remove("iDocCountInSap");
		MDC.remove("singleOrSSArticleCountInMongo");
		MDC.remove("singleOrSSArticleCountInSap");
		MDC.remove("varArticleCountInMongo");
		MDC.remove("varArticleCountInSap");
		MDC.remove("additionalIDocsInMongo");
		MDC.remove("additionalIDocsInSap");
		MDC.remove("prcDircCountInSap");
		MDC.remove("priceModifiedCountInSap");
		MDC.remove("siteNumInSap");
		MDC.remove("changeIndicatorInSap");
		MDC.remove("conditionTypeInSap");
		MDC.remove("uomInSap");
	}

	private void putDataIntegrityResultFieldsToMdc(final DataIntegrityResult dataIntegrityResult) {
		MDC.put(LOGGING_FIELD_START_TIME, dataIntegrityResult.getStartTime().toString());
		MDC.put(LOGGING_FIELD_END_TIME, dataIntegrityResult.getEndTime().toString());
		MDC.put(INTERFACE_TYPE, dataIntegrityResult.getInterfaceType().value());
		MDC.put("iDocCountInMongo", String.valueOf(dataIntegrityResult.getiDocCountInMongo()));
		MDC.put("iDocCountInSap", String.valueOf(dataIntegrityResult.getiDocCountInSap()));
		MDC.put("additionalIDocsInMongo", String.valueOf(dataIntegrityResult.getAdditionalIDocsInSap()));
		MDC.put("additionalIDocsInSap", String.valueOf(dataIntegrityResult.getAdditionalIDocsInSap()));
		MDC.put("prcDircCountInSap", String.valueOf(dataIntegrityResult.getPrcDircCountInSap()));
		MDC.put("priceModifiedCountInSap", String.valueOf(dataIntegrityResult.getPriceModifiedCountInSap()));
		MDC.put("siteNumInSap", String.valueOf(dataIntegrityResult.getSiteNumInSap()));
		MDC.put("changeIndicatorInSap", String.valueOf(dataIntegrityResult.getChangeIndicatorInSap()));
		MDC.put("conditionTypeInSap", String.valueOf(dataIntegrityResult.getConditionTypeInSap()));
		MDC.put("uomInSap", String.valueOf(dataIntegrityResult.getUomInSap()));
	}

	public I0882Parser(final CommonUtils commonUtils, final DataIntegrityProcessor priceDataIntegrityProcessor) {
		this.commonUtils = commonUtils;
		this.priceDataIntegrityProcessor = priceDataIntegrityProcessor;
	}

}
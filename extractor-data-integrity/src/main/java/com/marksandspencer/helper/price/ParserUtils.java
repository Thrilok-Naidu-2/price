package com.marksandspencer.helper.price;

import com.marksandspencer.extractor.domain.kafka.I0882Message;

import java.util.function.Predicate;

/*
 * Utility File to hold all common business methods
 */
public class ParserUtils {

	public static final String GENERIC_ARTICLE = "01-Generic article";

	public static final String SALES_SET = "10-Sales set";

	public static final String SINGLE_ARTICLE = "00-Single article";

	private static boolean mdHeaderNotEmpty(final I0882Message message) {
		return message.getPayload() != null
				&& message.getPayload().getFranchiseDataSet() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader() != null;
	}


	public static I0882Message.MdHeader getMdHeaderFromI0882Message(final I0882Message message) {
		if (mdHeaderNotEmpty(message)) {
			return message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader();
		} else {
			return null;
		}
	}

	public static Predicate<I0882Message.MdInterfaceItem> isMdArtVariantPresent() {
		return mdInterfaceItem -> null != mdInterfaceItem && null != mdInterfaceItem.getMdArtVariants();
	}

	public static Predicate<I0882Message.MdInterfaceItem> isItemGenericArticle() {
		return item -> item.getArticleCategory() != null && GENERIC_ARTICLE.equals(item.getArticleCategory());
	}

	public static Predicate<? super I0882Message.MdInterfaceItem> isItemSingleOrSsArticle() {
		return item -> item.getArticleCategory() != null && (SALES_SET.equals(item.getArticleCategory()) || SINGLE_ARTICLE.equals(item.getArticleCategory()));
	}


	public static String getMessageIDocNumber(final I0882Message message) {

		if (message.getPayload() != null
				&& message.getPayload().getFranchiseDataSet() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum() != null) {
			return message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum();
		}
		return null;
	}

}

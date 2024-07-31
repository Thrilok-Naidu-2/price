package com.marksandspencer.extractor.domain.kafka;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.time.Instant;
import java.util.List;

@XStreamAlias("MnSDocument")
public class GenericPriceMessage implements PriceMessage {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    @XStreamAlias("AssortmentList")
    public static class AssortmentList implements PricedArticle {

        @XStreamAlias("SiteNo")
        private String siteNo;

        @XStreamAlias("ArticleNo")
        private String articleNo;

        @XStreamAlias("AssortListType")
        private String assortmentListType;

        @XStreamAlias("AssortListChangeInd")
        private String assortmentListChangeIndicator;


        public String getSiteNo() {
            return siteNo;
        }

        public void setSiteNo(final String siteNo) {
            this.siteNo = siteNo;
        }

        public String getArticleNo() {
            return articleNo;
        }

        public void setArticleNo(final String articleNo) {
            this.articleNo = articleNo;
        }

        public String getAssortmentListType() {
            return assortmentListType;
        }

        public void setAssortmentListType(final String assortmentListType) {
            this.assortmentListType = assortmentListType;
        }

        public String getAssortmentListChangeIndicator() {
            return assortmentListChangeIndicator;
        }

        public void setAssortmentListChangeIndicator(final String assortmentListChangeIndicator) {
            this.assortmentListChangeIndicator = assortmentListChangeIndicator;
        }

    }

    public static class Payload {

        @XStreamImplicit
        private List<AssortmentList> assortmentList;

        public List<AssortmentList> getAssortmentList() {
            return assortmentList;
        }

        public void setAssortmentList(final List<AssortmentList> assortmentList) {
            this.assortmentList = assortmentList;
        }

    }

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private Instant createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        @XStreamAlias("IntegrationExtension")
        private IntegrationExtension integrationExtension;

        public Instant getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final Instant createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }

        public IntegrationExtension getIntegrationExtension() {
            return integrationExtension;
        }

        public void setIntegrationExtension(final IntegrationExtension integrationExtension) {
            this.integrationExtension = integrationExtension;
        }
    }

    public static class IntegrationExtension {

        @XStreamAlias("IDocNum")
        private String idocNum;

        @XStreamAlias("ReceiverPartnerNum")
        private String receiverPartnerNum;

        public String getIdocNum() {
            return idocNum;
        }

        public void setIdocNum(final String idocNum) {
            this.idocNum = idocNum;
        }

        public void setReceiverPartnerNum(final String receiverPartnerNum) {
            this.receiverPartnerNum = receiverPartnerNum;
        }

        public String getReceiverPartnerNum() {
            return receiverPartnerNum;
        }

    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public String getMessageId() {
        return header == null ? null : header.getMessageId();
    }

    public Instant getCreatedAt() {
        return header == null ? null : header.getCreatedAt();
    }

    public List<? extends PricedArticle> getPricedArticles() {
        return payload == null ? null : payload.getAssortmentList();
    }

    public String getPriceList() {
        if (header != null) {
            final IntegrationExtension integrationExtension = header.getIntegrationExtension();
            return integrationExtension == null ? null : integrationExtension.getReceiverPartnerNum();
        } else {
            return null;
        }
    }

    public String getIdocNumber() {
        if (header != null) {
            final IntegrationExtension integrationExtension = header.getIntegrationExtension();
            return integrationExtension == null ? null : integrationExtension.getIdocNum();
        } else {
            return null;
        }

    }
}
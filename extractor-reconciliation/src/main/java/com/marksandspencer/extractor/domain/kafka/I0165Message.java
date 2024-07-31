package com.marksandspencer.extractor.domain.kafka;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.time.Instant;
import java.util.List;

@XStreamAlias("MnSDocument")
public class I0165Message implements PriceMessage {

    @XStreamAlias("Header")
    private I0165Message.Header header;

    @XStreamAlias("Payload")
    private I0165Message.Payload payload;

    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }


    @XStreamAlias("Article")
    public static class Article implements PricedArticle {

        @XStreamAlias("SiteNo")
        private String siteNo;

        @XStreamAlias("ArticleNo")
        private String articleNo;

        @XStreamAlias("AssortListChangeInd")
        private String assortmentListChangeIndicator;

        @XStreamAlias("AssortmentTypeInd")
        private String assortmentListType;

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

        public void setAssortmentListType(String assortmentListType) {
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

        @XStreamAlias("Pricing")
        private I0165Message.Pricing pricing;

        public Pricing getPricing() {
            return pricing;
        }

        public void setPricing(final Pricing pricing) {
            this.pricing = pricing;
        }
    }

    public static class Pricing {

        @XStreamImplicit
        private List<I0165Message.Article> articles;

        public List<Article> getArticles() {
            return articles;
        }

        public void setArticles(final List<Article> articles) {
            this.articles = articles;
        }
    }

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private Instant createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        @XStreamAlias("IntegrationExtension")
        private GenericPriceMessage.IntegrationExtension integrationExtension;

        public Instant getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final Instant createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }

        public GenericPriceMessage.IntegrationExtension getIntegrationExtension() {
            return integrationExtension;
        }

        public void setIntegrationExtension(final GenericPriceMessage.IntegrationExtension integrationExtension) {
            this.integrationExtension = integrationExtension;
        }
    }

    public static class IntegrationExtension {

        @XStreamAlias("ReceiverPartnerNum")
        private String receiverPartnerNum;

        @XStreamAlias("IDocNum")
        private String idocNum;

        public void setReceiverPartnerNum(final String receiverPartnerNum) {
            this.receiverPartnerNum = receiverPartnerNum;
        }

        public String getReceiverPartnerNum() {
            return receiverPartnerNum;
        }

    }

    public String getMessageId() {
        return header == null ? null : header.getMessageId();
    }

    public Instant getCreatedAt() {
        return header == null ? null : header.getCreatedAt();
    }

    public List<? extends PricedArticle> getPricedArticles() {
        return payload == null ? null : payload.getPricing().getArticles();
    }

    public String getIdocNumber() {
        return header.getIntegrationExtension().getIdocNum();

    }
}

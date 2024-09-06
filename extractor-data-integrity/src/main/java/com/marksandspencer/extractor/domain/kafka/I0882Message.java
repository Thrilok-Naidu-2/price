package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;

@XStreamAlias("MnSDocument")
public class I0882Message {

    @XStreamAlias("Header")
    private Header header;

    public I0882Message(I0882Message message) {
        this.header = message.header;
        this.payload = message.payload;
    }

    @XStreamAlias("Payload")
    private Payload payload;

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        @XStreamAlias(("CorrelationId"))
        private String correlationId;

        @XStreamAlias("IntegrationExtension")
        private IntegrationExtension integrationExtension;

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }

        public String getCorrelationId() {
            return correlationId;
        }

        public void setCorrelationId(String correlationId) {
            this.correlationId = correlationId;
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
        private String iDocNum;

        public String getiDocNum() {
            return iDocNum;
        }

        public void setiDocNum(final String idocNum) {
            this.iDocNum = idocNum;
        }
    }

    public static class Payload {
        @XStreamAlias("ZSDB_FDS")
        private FranchiseDataSet franchiseDataSet;

        public FranchiseDataSet getFranchiseDataSet() {
            return franchiseDataSet;
        }

        public void setFranchiseDataSet(final FranchiseDataSet franchiseDataSet) {
            this.franchiseDataSet = franchiseDataSet;
        }
    }

    public static class FranchiseDataSet {

        @XStreamAlias("IDOC")
        private IDoc idoc;

        public IDoc getIdoc() {
            return idoc;
        }

        public void setIdoc(final IDoc idoc) {
            this.idoc = idoc;
        }
    }

    public static class IDoc {

        @XStreamAlias("EDI_DC40")
        private IDocMetadata iDocMetadata;

        @XStreamAlias("Z1MD_HEADER_FP")
        private MdHeader mdHeader;

        public IDocMetadata getiDocMetadata() {
            return iDocMetadata;
        }

        public MdHeader getMdHeader() {
            return mdHeader;
        }

        public void setMdHeader(final MdHeader mdHeader) {
            this.mdHeader = mdHeader;
        }

        public void setiDocMetadata(final IDocMetadata idocMetadata) {
            this.iDocMetadata = idocMetadata;

        }

    }

    public static class MdHeader {

        @XStreamImplicit(itemFieldName = "Z1MD_INTERFACE")
        private List<MdInterface> mdInterfaces;

        @XStreamAlias("FP_SITE_CAT")
        private String franchiseName;

        @XStreamAlias("STATIM")
        private String startTime;

        @XStreamAlias("ENDTIM")
        private String endTime;

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(final String endTime) {
            this.endTime = endTime;
        }

        public List<MdInterface> getMdInterfaces() {
            return mdInterfaces;
        }

        public void setMdInterfaces(final List<MdInterface> mdInterfaces) {
            this.mdInterfaces = mdInterfaces;
        }

        public String getFranchiseName() {
            return franchiseName;
        }

        public void setFranchiseName(final String franchiseName) {
            this.franchiseName = franchiseName;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(final String startTime) {
            this.startTime = startTime;
        }
    }

    public static class MdInterface {

        @XStreamAlias("INTERFACE")
        private String interfaceName;

        @XStreamAlias("MESTYP")
        private String messageType;

        @XStreamAlias("IDOCTP")
        private String iDocType;

        @XStreamAlias("CIMTYP")
        private String cimType;

        @XStreamAlias("DIRECT")
        private String directionOfIdoc;

        @XStreamAlias("IDOC_COUNT")
        private String idocCount;

        @XStreamAlias("PRC_DIRC_COUNT")
        private String priceDirectCount;

        @XStreamAlias("PRC_MODI_COUNT")
        private String priceModifiedCount;

        @XStreamAlias("UNIQUE_VENDOR_COUNT")
        private String uniqueVendorCount;

        @XStreamAlias("CLASS_COUNT")
        private String classCount;

        @XStreamAlias("CLASS_GROUP_COUNT")
        private String classGroupCount;

        @XStreamAlias("SITE_COUNT")
        private String siteCount;

        @XStreamAlias("OVERALL_NODE_COUNT")
        private String overallNodeCount;

        @XStreamImplicit(itemFieldName = "Z1MD_INTERFACEITEM")
        private List<MdInterfaceItem> mdInterfaceItems;

        @XStreamImplicit(itemFieldName = "Z1MD_PRICE_STATS")
        private List<MdPriceStats> mdPriceStatusList;

        @XStreamAlias("Z1MD_ARTICLE_STATS")
        private MdArticleStats mdArticleStatus;

        @XStreamImplicit(itemFieldName = "Z1MD_VENDOR_STATS")
        private List<MdVendorStats> mdVendorStatsList;

        @XStreamImplicit(itemFieldName = "Z1MD_ARTHIER_STATS")
        private List<MdArthierStatus> mdArthierStatusList;

        public String getInterfaceName() {
            return interfaceName;
        }

        public void setInterfaceName(final String interfaceName) {
            this.interfaceName = interfaceName;
        }

        public String getMessageType() {
            return messageType;
        }

        public void setMessageType(final String messageType) {
            this.messageType = messageType;
        }

        public String getiDocType() {
            return iDocType;
        }

        public void setiDocType(final String idocType) {
            this.iDocType = idocType;
        }

        public String getCimType() {
            return cimType;
        }

        public void setCimType(final String cimType) {
            this.cimType = cimType;
        }

        public String getDirectionOfIdoc() {
            return directionOfIdoc;
        }

        public void setDirectionOfIdoc(final String directionOfIdoc) {
            this.directionOfIdoc = directionOfIdoc;
        }

        public String getIdocCount() {
            return idocCount;
        }

        public void setIdocCount(final String idocCount) {
            this.idocCount = idocCount;
        }

        public String getPriceDirectCount() {
            return priceDirectCount;
        }

        public void setPriceDirectCount(final String priceDirectCount) {
            this.priceDirectCount = priceDirectCount;
        }

        public String getPriceModifiedCount() {
            return priceModifiedCount;
        }

        public void setPriceModifiedCount(final String priceModifiedCount) {
            this.priceModifiedCount = priceModifiedCount;
        }

        public String getUniqueVendorCount() {
            return uniqueVendorCount;
        }

        public void setUniqueVendorCount(final String uniqueVendorCount) {
            this.uniqueVendorCount = uniqueVendorCount;
        }

        public String getClassCount() {
            return classCount;
        }

        public void setClassCount(final String classCount) {
            this.classCount = classCount;
        }

        public String getClassGroupCount() {
            return classGroupCount;
        }

        public void setClassGroupCount(final String classGroupCount) {
            this.classGroupCount = classGroupCount;
        }

        public String getSiteCount() {
            return siteCount;
        }

        public void setSiteCount(final String siteCount) {
            this.siteCount = siteCount;
        }

        public String getOverallNodeCount() {
            return overallNodeCount;
        }

        public void setOverallNodeCount(final String overallNodeCount) {
            this.overallNodeCount = overallNodeCount;
        }

        public List<MdInterfaceItem> getMdInterfaceItems() {
            return mdInterfaceItems;
        }

        public void setMdInterfaceItems(final List<MdInterfaceItem> mdInterfaceItems) {
            this.mdInterfaceItems = mdInterfaceItems;
        }

        public List<MdPriceStats> getMdPriceStatusList() {
            return mdPriceStatusList;
        }

        public void setMdPriceStatusList(final List<MdPriceStats> mdPriceStatusList) {
            this.mdPriceStatusList = mdPriceStatusList;
        }

        public MdArticleStats getMdArticleStatus() {
            return mdArticleStatus;
        }

        public void setMdArticleStatus(final MdArticleStats mdArticleStatus) {
            this.mdArticleStatus = mdArticleStatus;
        }

        public List<MdVendorStats> getMdVendorStatsList() {
            return mdVendorStatsList;
        }

        public void setMdVendorStatsList(final List<MdVendorStats> mdVendorStatsList) {
            this.mdVendorStatsList = mdVendorStatsList;
        }

        public List<MdArthierStatus> getMdArthierStatusList() {
            return mdArthierStatusList;
        }

        public void setMdArthierStatusList(final List<MdArthierStatus> mdArthierStatusList) {
            this.mdArthierStatusList = mdArthierStatusList;
        }
    }

    public static class IDocMetadata {

        @XStreamAlias("TABNAM")
        private String tabnam;

        @XStreamAlias("MANDT")
        private String mandt;

        @XStreamAlias("DOCNUM")
        private String docNum;

        @XStreamAlias("DOCREL")
        private String docrel;

        @XStreamAlias("STATUS")
        private String status;

        @XStreamAlias("DIRECT")
        private String direct;

        @XStreamAlias("OUTMOD")
        private String outmod;

        @XStreamAlias("IDOCTYP")
        private String iDocType;

        @XStreamAlias("MESTYP")
        private String messageType;

        @XStreamAlias("SNDPOR")
        private String sndpor;

        @XStreamAlias("SNDPRT")
        private String sndprt;

        @XStreamAlias("SNDPRN")
        private String sndprn;

        @XStreamAlias("RCVPOR")
        private String rcvpor;

        @XStreamAlias("RCVPRT")
        private String rcvprt;

        @XStreamAlias("RCVPRN")
        private String rcvprn;

        @XStreamAlias("CREDAT")
        private String createdAt;

        @XStreamAlias("CRETIM")
        private String createdTime;

        @XStreamAlias("SERIAL")
        private String serial;

        public String getTabnam() {
            return tabnam;
        }

        public void setTabnam(final String tabnam) {
            this.tabnam = tabnam;
        }

        public String getMandt() {
            return mandt;
        }

        public void setMandt(final String mandt) {
            this.mandt = mandt;
        }

        public String getDocNum() {
            return docNum;
        }

        public void setDocNum(final String docNum) {
            this.docNum = docNum;
        }

        public String getDocrel() {
            return docrel;
        }

        public void setDocrel(final String docrel) {
            this.docrel = docrel;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(final String status) {
            this.status = status;
        }

        public String getDirect() {
            return direct;
        }

        public void setDirect(final String direct) {
            this.direct = direct;
        }

        public String getOutmod() {
            return outmod;
        }

        public void setOutmod(final String outmod) {
            this.outmod = outmod;
        }

        public String getiDocType() {
            return iDocType;
        }

        public void setiDocType(final String idocType) {
            this.iDocType = idocType;
        }

        public String getMessageType() {
            return messageType;
        }

        public void setMessageType(final String messageType) {
            this.messageType = messageType;
        }

        public String getSndpor() {
            return sndpor;
        }

        public void setSndpor(final String sndpor) {
            this.sndpor = sndpor;
        }

        public String getSndprt() {
            return sndprt;
        }

        public void setSndprt(final String sndprt) {
            this.sndprt = sndprt;
        }

        public String getSndprn() {
            return sndprn;
        }

        public void setSndprn(final String sndprn) {
            this.sndprn = sndprn;
        }

        public String getRcvpor() {
            return rcvpor;
        }

        public void setRcvpor(final String rcvpor) {
            this.rcvpor = rcvpor;
        }

        public String getRcvprt() {
            return rcvprt;
        }

        public void setRcvprt(final String rcvprt) {
            this.rcvprt = rcvprt;
        }

        public String getRcvprn() {
            return rcvprn;
        }

        public void setRcvprn(final String rcvprn) {
            this.rcvprn = rcvprn;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getCreatedTime() {
            return createdTime;
        }

        public void setCreatedTime(final String createdTime) {
            this.createdTime = createdTime;
        }

        public String getSerial() {
            return serial;
        }

        public void setSerial(final String serial) {
            this.serial = serial;
        }
    }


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


    public static class MdInterfaceItem {

        @XStreamAlias("IDOC_NO")
        private String iDocNum;

        @XStreamAlias("CREDAT")
        private String iDocCreationDate;

        @XStreamAlias("CRETIM")
        private String iDocCreationTime;

        @XStreamAlias("WERKS")
        private String site;


        @XStreamImplicit(itemFieldName = "Z1MD_ARTICLES")
        private List<MdArticle> mdArtticles;

        @XStreamAlias("KUNNR")
        private String customer;

        @XStreamAlias("GLN_MAP")
        private String locationCode;

        @XStreamAlias("ARTL_CAT")
        private String articleCategory;

        @XStreamAlias("ARTICLE")
        private String articleNumber;

        @XStreamAlias("ACC_GRP")
        private String accountGroup;

        @XStreamAlias("VENDOR_ID")
        private String vendorId;

        @XStreamAlias("CLASS")
        private String classDesc;

        @XStreamImplicit(itemFieldName = "Z1MD_ART_VARKEY")
        private List<MdArtVariant> mdArtVariants;

        public String getiDocNum() {
            return iDocNum;
        }

        public void setiDocNum(final String idocNum) {
            this.iDocNum = idocNum;
        }

        public String getiDocCreationDate() {
            return iDocCreationDate;
        }

        public void setiDocCreationDate(final String idocCreationDate) {
            this.iDocCreationDate = idocCreationDate;
        }

        public String getiDocCreationTime() {
            return iDocCreationTime;
        }

        public void setiDocCreationTime(final String idocCreationTime) {
            this.iDocCreationTime = idocCreationTime;
        }

        public String getSite() {
            return site;
        }

        public void setSite(final String site) {
            this.site = site;
        }

        public String getCustomer() {
            return customer;
        }

        public void setCustomer(final String customer) {
            this.customer = customer;
        }

        public String getLocationCode() {
            return locationCode;
        }

        public void setLocationCode(final String locationCode) {
            this.locationCode = locationCode;
        }

        public String getArticleCategory() {
            return articleCategory;
        }

        public void setArticleCategory(final String articleCategory) {
            this.articleCategory = articleCategory;
        }

        public String getAccountGroup() {
            return accountGroup;
        }

        public void setAccountGroup(final String accountGroup) {
            this.accountGroup = accountGroup;
        }

        public String getVendorId() {
            return vendorId;
        }

        public void setVendorId(final String vendorId) {
            this.vendorId = vendorId;
        }

        public String getClassDesc() {
            return classDesc;
        }

        public void setClassDesc(final String classDesc) {
            this.classDesc = classDesc;
        }

        public String getArticleNumber() {
            return articleNumber;
        }

        public void setArticleNumber(final String articleNumber) {
            this.articleNumber = articleNumber;
        }


        public List<MdArtVariant> getMdArtVariants() {
            return mdArtVariants;
        }

        public void setMdArtVariants(final List<MdArtVariant> mdArtVariants) {
            this.mdArtVariants = mdArtVariants;
        }

        public List<MdArticle> getMdArtticles() {
            return mdArtticles;
        }

        public void setMdArtticles(List<MdArticle> mdArtticles) {
            this.mdArtticles = mdArtticles;
        }
    }

    public static class MdPriceStats {

        @XStreamAlias("SITE_NO")
        private String pricingSiteNum;

        @XStreamAlias("CHG_ID")
        private String changeIndicator;

        @XStreamAlias("COND_TYPE")
        private String conditionType;

        @XStreamAlias("PRICE_UOM")
        private String uom;

        @XStreamAlias("COND_COUNT")
        private String conditionCount;

        public String getPricingSiteNum() {
            return pricingSiteNum;
        }

        public void setPricingSiteNum(final String pricingSiteNum) {
            this.pricingSiteNum = pricingSiteNum;
        }

        public String getChangeIndicator() {
            return changeIndicator;
        }

        public void setChangeIndicator(final String changeIndicator) {
            this.changeIndicator = changeIndicator;
        }

        public String getConditionType() {
            return conditionType;
        }

        public void setConditionType(final String conditionType) {
            this.conditionType = conditionType;
        }

        public String getUom() {
            return uom;
        }

        public void setUom(final String uom) {
            this.uom = uom;
        }

        public String getConditionCount() {
            return conditionCount;
        }

        public void setConditionCount(final String conditionCount) {
            this.conditionCount = conditionCount;
        }
    }

    public static class MdArticleStats {

        @XStreamAlias("GENERIC_ART_CNT")
        private String genericArticleCount;

        @XStreamAlias("VAR_ARTCNT")
        private String variantArticleCount;

        @XStreamAlias("SINGLE_SS_ART_COUNT")
        private String singleOrSalesSetArticleCount;



        public String getGenericArticleCount() {
            return genericArticleCount;
        }

        public void setGenericArticleCount(final String genericArticleCount) {
            this.genericArticleCount = genericArticleCount;
        }

        public String getVariantArticleCount() {
            return variantArticleCount;
        }

        public void setVariantArticleCount(final String variantArticleCount) {
            this.variantArticleCount = variantArticleCount;
        }

        public String getSingleOrSalesSetArticleCount() {
            return singleOrSalesSetArticleCount;
        }

        public void setSingleOrSalesSetArticleCount(final String singleOrSalesSetArticleCount) {
            this.singleOrSalesSetArticleCount = singleOrSalesSetArticleCount;
        }

    }

    private static class MdVendorStats {
        @XStreamAlias("ACC_GRP")
        private String accountGroup;

        public String getAccountGroup() {
            return accountGroup;
        }

        public void setAccountGroup(final String accountGroup) {
            this.accountGroup = accountGroup;
        }

        public String getVendorCount() {
            return vendorCount;
        }

        public void setVendorCount(final String vendorCount) {
            this.vendorCount = vendorCount;
        }

        @XStreamAlias("COUNT")

        private String vendorCount;

    }

    private static class MdArthierStatus {

        @XStreamAlias("HIER_LEVEL")
        private String hierarchyLevel;

        @XStreamAlias("NODE_COUNT")
        private String nodeCount;

        public String getHierarchyLevel() {
            return hierarchyLevel;
        }

        public void setHierarchyLevel(final String hierarchyLevel) {
            this.hierarchyLevel = hierarchyLevel;
        }

        public String getNodeCount() {
            return nodeCount;
        }

        public void setNodeCount(final String nodeCount) {
            this.nodeCount = nodeCount;
        }
    }

    public static class MdArtVariant {
        @XStreamAlias("VARIANT")
        private String variantArticle;

        public String getVariantArticle() {
            return variantArticle;
        }

        public void setVariantArticle(final String variantArticle) {
            this.variantArticle = variantArticle;
        }
    }

    public static class MdArticle {
        @XStreamImplicit(itemFieldName = "ARTICLENUMBER")
        private List<String> articleNumber;

        public List<String> getArticleNumber() {
            return articleNumber;
        }

        public void setArticleNumber(List<String> articleNumber) {
            this.articleNumber = articleNumber;
        }
    }
}
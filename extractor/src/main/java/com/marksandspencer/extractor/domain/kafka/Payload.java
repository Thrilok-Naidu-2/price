
package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.persistence.enums.MsgType;
import com.marksandspencer.extractor.domain.persistence.enums.OrderType;
import com.marksandspencer.extractor.domain.persistence.enums.ReceivingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.ShippingMethod;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;


/**
 * Purchase order meta data within event. Version 1.01 - rebaselined release 14/12/2018
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"orderNumber",
		"orderType",
		"msgType",
		"sendingLocationType",
		"sendingLocationId",
		"sendSapCode",
		"supplierFactoryId",
		"purchDept",
		"timestamp",
		"initialOrderRef",
		"initialOrderDate",
		"receivingLocationType",
		"receivingLocationId",
		"recSapCode",
		"requestedDeliveryDate",
		"fobDate",
		"forwardingAgentId",
		"invoicingPartyId",
		"orderingPartyId",
		"rtmPartyId",
		"reprocessorPartyId",
		"shippingMethod",
		"lineItems" })
public class Payload {

	@JsonProperty("orderNumber")
	@JsonPropertyDescription("This is the PO number mapped from E1EDK01/BELNR")
	@Size(max = 35)
	@NotNull
	public String orderNumber;

	@JsonProperty("orderType")
	@JsonPropertyDescription("This is the type of order mapped from E1EDK01/BSART, where if the first 2 chars are 'ZP' then PurchaseOrder and if the first 2 chars are 'ZS' then STO")
	@NotNull
	public OrderType orderType;

	@JsonProperty("msgType")
	@JsonPropertyDescription("This is the type of PO mapped from EDI_DC40/MESTYP ORDERS = create, ORDCHG = change. Delete is setting quantity to zero via a change")
	@NotNull
	public MsgType msgType;

	@JsonProperty("sendingLocationType")
	@JsonPropertyDescription("Determine if the Location refers to a site or supplier")
	@NotNull
	public SendingLocationType sendingLocationType;

	@JsonProperty("sendingLocationId")
	@JsonPropertyDescription("GLN of Sending location (if location) or Supplier")
	@Size(min = 13, max = 13)
	@NotNull
	public String sendingLocationId;

	@JsonProperty("sendSapCode")
	@JsonPropertyDescription("legacy site/supplier ID from SAP for applications not able to build GLN. if sendingLocationType = Location. Look for a segment where PARVW = 'LW' - mapped from PARTN.  if sendingLocationType= Supplier, then look in segment where E1EDKA1/PARVW = 'LF' and map PARTN. ")
	@Size(max = 10)
	public String sendSapCode;

	@JsonProperty("supplierFactoryId")
	@JsonPropertyDescription("Id of supplying Factory Only if sendingLocationType = Supplier. Look for a segment where PARVW = 'ZF' - mapped from PARTN and convert to GLN")
	@Size(min = 13, max = 13)
	public String supplierFactoryId;

	@JsonProperty("purchDept")
	@JsonPropertyDescription("currently POs can only be raised on a per dept basis, and this is used to define the department.Look for a segment where PARVW = 'AG' - mapped from PAGRU")
	@NotNull
	public String purchDept;

	@JsonProperty("timestamp")
	@JsonPropertyDescription("creation timestamp. Map from concatenation of  EDI_DC40/CREDAT and EDI_DC40/CRETIM and add timezone reference. should include timezone")
	@NotNull
	public String timestamp;

	@JsonProperty("initialOrderRef")
	@JsonPropertyDescription("Used to defined the id of the order demand that triggered the PO, or STO")
	@NotNull
	public String initialOrderRef = "0";

	@JsonProperty("initialOrderDate")
	@JsonPropertyDescription("Date initial order request was raised - all scenarios. A default of 0000-00-00 is set when no InitialOrder is set")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	@NotNull
	public String initialOrderDate = "0000-00-00";

	@JsonProperty("receivingLocationType")
	@JsonPropertyDescription("Defines if the receiving party is a location or a customer")
	@NotNull
	public ReceivingLocationType receivingLocationType;

	@JsonProperty("receivingLocationId")
	@JsonPropertyDescription("GLN of receiving Site that is receiving the dispatched stock. look in segment where E1EDKA1/PARVW = 'WE' and map Z1PR_E1EDKA1_001.PARTN and convert to GLN")
	@Size(min = 13, max = 13)
	@NotNull
	public String receivingLocationId;

	@JsonProperty("recSapCode")
	@JsonPropertyDescription("legacy site ID from SAP for applications not able to build GLN. look in segment where E1EDKA1/PARVW = 'WE' and map PARTN")
	@Size(max = 4)
	public String recSapCode;

	@JsonProperty("requestedDeliveryDate")
	@JsonPropertyDescription("Date of requested delivery to receiving site. Mapped from  first E1EDP01/E1EDP20/EDATU where E1EDP01/ACTION does not equal 003")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	@NotNull
	public String requestedDeliveryDate;

	@JsonProperty("fobDate")
	@JsonPropertyDescription("Date of requested FOB date. Map from E1EDP01/Z1PR_GM_E1EDP01/ZZ_GM_FOB_DATE")
	@Pattern(regexp = "^[0-9]{4}-[0-1][0-9]-[0-3][0-9]")
	public String fobDate;

	@JsonProperty("forwardingAgentId")
	@JsonPropertyDescription("defines the forwading agent of the vendor. if segment where E1EDKA1/PARVW = 'SP' exists then map PARTN")
	public String forwardingAgentId;

	@JsonProperty("invoicingPartyId")
	@JsonPropertyDescription("defines the party the invoice should be raised to of the vendor. if segment where E1EDKA1/PARVW = 'RS' exists then map PARTN ")
	public String invoicingPartyId;

	@JsonProperty("orderingPartyId")
	@JsonPropertyDescription("defines the party where the order should be sent to if using this location.   if segment where E1EDKA1/PARVW = 'BA' exists then map PARTN")
	public String orderingPartyId;

	@JsonProperty("rtmPartyId")
	@JsonPropertyDescription("defines the party where the order should be sent to if segment where E1EDKA1/PARVW = 'ZR' exists then map PARTN ")
	public String rtmPartyId;

	@JsonProperty("reprocessorPartyId")
	@JsonPropertyDescription("defines the party where the order should be sent to if segment where E1EDKA1/PARVW = 'Z1' exists then map PARTN ")
	public String reprocessorPartyId;

	@JsonProperty("shippingMethod")
	@JsonPropertyDescription("defines how the goods are shipped. Mapped from E1EDK01/Z1PR_GM_E1EDK01/ZZ_GM_SHIPMENT_METHOD where 1=Sea, 2=Rail, 3=Road, 4=Air, Z=SeaAir, else NotDefined")
	public ShippingMethod shippingMethod;

	@JsonProperty("lineItems")
	@JsonPropertyDescription("The contents of the PO. As this is a mandatroy field, then it must be possible to have a quantity of zero, if looking to delete a line item")
	@Valid
	@NotNull
	public List<LineItem> lineItems = null;

	public String getOrderNumber() {
		return orderNumber;
	}

	public void setOrderNumber(final String orderNumber) {
		this.orderNumber = orderNumber;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(final OrderType orderType) {
		this.orderType = orderType;
	}

	public MsgType getMsgType() {
		return msgType;
	}

	public void setMsgType(final MsgType msgType) {
		this.msgType = msgType;
	}

	public SendingLocationType getSendingLocationType() {
		return sendingLocationType;
	}

	public void setSendingLocationType(final SendingLocationType sendingLocationType) {
		this.sendingLocationType = sendingLocationType;
	}

	public String getSendingLocationId() {
		return sendingLocationId;
	}

	public void setSendingLocationId(final String sendingLocationId) {
		this.sendingLocationId = sendingLocationId;
	}

	public String getSendSapCode() {
		return sendSapCode;
	}

	public void setSendSapCode(final String sendSapCode) {
		this.sendSapCode = sendSapCode;
	}

	public String getSupplierFactoryId() {
		return supplierFactoryId;
	}

	public void setSupplierFactoryId(final String supplierFactoryId) {
		this.supplierFactoryId = supplierFactoryId;
	}

	public String getPurchDept() {
		return purchDept;
	}

	public void setPurchDept(final String purchDept) {
		this.purchDept = purchDept;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(final String timestamp) {
		this.timestamp = timestamp;
	}

	public String getInitialOrderRef() {
		return initialOrderRef;
	}

	public void setInitialOrderRef(final String initialOrderRef) {
		this.initialOrderRef = initialOrderRef;
	}

	public String getInitialOrderDate() {
		return initialOrderDate;
	}

	public void setInitialOrderDate(final String initialOrderDate) {
		this.initialOrderDate = initialOrderDate;
	}

	public ReceivingLocationType getReceivingLocationType() {
		return receivingLocationType;
	}

	public void setReceivingLocationType(final ReceivingLocationType receivingLocationType) {
		this.receivingLocationType = receivingLocationType;
	}

	public String getReceivingLocationId() {
		return receivingLocationId;
	}

	public void setReceivingLocationId(final String receivingLocationId) {
		this.receivingLocationId = receivingLocationId;
	}

	public String getRecSapCode() {
		return recSapCode;
	}

	public void setRecSapCode(final String recSapCode) {
		this.recSapCode = recSapCode;
	}

	public String getRequestedDeliveryDate() {
		return requestedDeliveryDate;
	}

	public void setRequestedDeliveryDate(final String requestedDeliveryDate) {
		this.requestedDeliveryDate = requestedDeliveryDate;
	}

	public String getFobDate() {
		return fobDate;
	}

	public void setFobDate(final String fobDate) {
		this.fobDate = fobDate;
	}

	public String getForwardingAgentId() {
		return forwardingAgentId;
	}

	public void setForwardingAgentId(final String forwardingAgentId) {
		this.forwardingAgentId = forwardingAgentId;
	}

	public String getInvoicingPartyId() {
		return invoicingPartyId;
	}

	public void setInvoicingPartyId(final String invoicingPartyId) {
		this.invoicingPartyId = invoicingPartyId;
	}

	public String getOrderingPartyId() {
		return orderingPartyId;
	}

	public void setOrderingPartyId(final String orderingPartyId) {
		this.orderingPartyId = orderingPartyId;
	}

	public String getRtmPartyId() {
		return rtmPartyId;
	}

	public void setRtmPartyId(final String rtmPartyId) {
		this.rtmPartyId = rtmPartyId;
	}

	public String getReprocessorPartyId() {
		return reprocessorPartyId;
	}

	public void setReprocessorPartyId(final String reprocessorPartyId) {
		this.reprocessorPartyId = reprocessorPartyId;
	}

	public ShippingMethod getShippingMethod() {
		return shippingMethod;
	}

	public void setShippingMethod(final ShippingMethod shippingMethod) {
		this.shippingMethod = shippingMethod;
	}

	public List<LineItem> getLineItems() {
		return lineItems;
	}

	public void setLineItems(final List<LineItem> lineItems) {
		this.lineItems = lineItems;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final Payload payload = (Payload) o;

		return new EqualsBuilder()
				.append(orderNumber, payload.orderNumber)
				.append(orderType, payload.orderType)
				.append(msgType, payload.msgType)
				.append(sendingLocationType, payload.sendingLocationType)
				.append(sendingLocationId, payload.sendingLocationId)
				.append(sendSapCode, payload.sendSapCode)
				.append(supplierFactoryId, payload.supplierFactoryId)
				.append(purchDept, payload.purchDept)
				.append(timestamp, payload.timestamp)
				.append(initialOrderRef, payload.initialOrderRef)
				.append(initialOrderDate, payload.initialOrderDate)
				.append(receivingLocationType, payload.receivingLocationType)
				.append(receivingLocationId, payload.receivingLocationId)
				.append(recSapCode, payload.recSapCode)
				.append(requestedDeliveryDate, payload.requestedDeliveryDate)
				.append(fobDate, payload.fobDate)
				.append(forwardingAgentId, payload.forwardingAgentId)
				.append(invoicingPartyId, payload.invoicingPartyId)
				.append(orderingPartyId, payload.orderingPartyId)
				.append(rtmPartyId, payload.rtmPartyId)
				.append(reprocessorPartyId, payload.reprocessorPartyId)
				.append(shippingMethod, payload.shippingMethod)
				.append(lineItems, payload.lineItems)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(orderNumber)
				.append(orderType)
				.append(msgType)
				.append(sendingLocationType)
				.append(sendingLocationId)
				.append(sendSapCode)
				.append(supplierFactoryId)
				.append(purchDept)
				.append(timestamp)
				.append(initialOrderRef)
				.append(initialOrderDate)
				.append(receivingLocationType)
				.append(receivingLocationId)
				.append(recSapCode)
				.append(requestedDeliveryDate)
				.append(fobDate)
				.append(forwardingAgentId)
				.append(invoicingPartyId)
				.append(orderingPartyId)
				.append(rtmPartyId)
				.append(reprocessorPartyId)
				.append(shippingMethod)
				.append(lineItems)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("orderNumber", orderNumber)
				.append("orderType", orderType)
				.append("msgType", msgType)
				.append("sendingLocationType", sendingLocationType)
				.append("sendingLocationId", sendingLocationId)
				.append("sendSapCode", sendSapCode)
				.append("supplierFactoryId", supplierFactoryId)
				.append("purchDept", purchDept)
				.append("timestamp", timestamp)
				.append("initialOrderRef", initialOrderRef)
				.append("initialOrderDate", initialOrderDate)
				.append("receivingLocationType", receivingLocationType)
				.append("receivingLocationId", receivingLocationId)
				.append("recSapCode", recSapCode)
				.append("requestedDeliveryDate", requestedDeliveryDate)
				.append("fobDate", fobDate)
				.append("forwardingAgentId", forwardingAgentId)
				.append("invoicingPartyId", invoicingPartyId)
				.append("orderingPartyId", orderingPartyId)
				.append("rtmPartyId", rtmPartyId)
				.append("reprocessorPartyId", reprocessorPartyId)
				.append("shippingMethod", shippingMethod)
				.append("lineItems", lineItems)
				.toString();
	}
}

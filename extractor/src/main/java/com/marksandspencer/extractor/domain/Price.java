package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Transient;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)

public class Price implements Cloneable {

	@JsonProperty
	private String articleNo;

	@Transient
	public String siteNo;

	public String getSiteNo() {
		return siteNo;
	}

	public List<PriceInfo> getPriceInfoList() {
		return priceInfoList;
	}

	public void setPriceInfoList(final List<PriceInfo> priceInfoList) {
		this.priceInfoList = priceInfoList;
	}

	@JsonProperty
	private List<PriceInfo> priceInfoList;


	public void setSiteNo(final String siteNo) {
		this.siteNo = siteNo;
	}

	public String getArticleNo() {
		return articleNo;
	}

	public void setArticleNo(final String articleNo) {
		this.articleNo = articleNo;
	}



	@Override
	public String toString() {
		return "Price{"
				+ "articleNo='" + articleNo + '\''
				+ ", priceInfoList='" + priceInfoList.toString() + '\''
				+ '}';
	}

	@Override
	public Price clone(){
		Price p = new Price();
		p.setPriceInfoList(this.getPriceInfoList());
		p.setSiteNo(this.getSiteNo());
		p.setArticleNo(this.getArticleNo());
		return p;
	}

}

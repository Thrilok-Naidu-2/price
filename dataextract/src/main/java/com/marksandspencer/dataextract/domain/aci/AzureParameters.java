package com.marksandspencer.dataextract.domain.aci;

import org.springframework.beans.factory.annotation.Value;

public class AzureParameters {

    @Value("${azure.containerinstance.client}")
    private String clientId;

    @Value("${azure.containerinstance.tenantId}")
    private String tenantId;

    @Value("${azure.containerinstance.secret}")
    private String secret;

    @Value("${azure.containerinstance.subscriptionId}")
    private String subscriptionId;

    @Value("${azure.containerinstance.resourceGroupName}")
    private String resourceGroupName;

    @Value("${azure.containerinstance.aciName}")
    private String aciName;

    @Value("${azure.containerinstance.imageName}")
    private String imageName;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public String getResourceGroupName() {
        return resourceGroupName;
    }

    public void setResourceGroupName(String resourceGroupName) {
        this.resourceGroupName = resourceGroupName;
    }

    public String getAciName() {
        return aciName;
    }

    public void setAciName(String aciName) {
        this.aciName = aciName;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }
}
package com.marksandspencer.dataextract.domain.aci;

// need to decomission this class after kube pod deployment works smoothly
public class AzureParameters {

    public AzureParameters(final String clientId, final String tenantId, final String secret, final String subscriptionId, final String resourceGroupName,
                           final String aciName, final String imageName, final String imageRegistryUrl, final String imageRegistryUserId,
                           final String imageRegistryPassword) {
        this.imageName = imageName;
        this.aciName = aciName;
        this.subscriptionId = subscriptionId;
        this.secret = secret;
        this.tenantId = tenantId;
        this.clientId = clientId;
        this.resourceGroupName = resourceGroupName;
        this.imageRegistryUrl = imageRegistryUrl;
        this.imageRegistryUserId = imageRegistryUserId;
        this.imageRegistryPassword = imageRegistryPassword;

    }

    private String clientId;

    private String tenantId;

    private String secret;

    private String subscriptionId;

    private String resourceGroupName;

    private String aciName;

    private String imageName;

    private String imageRegistryUrl;

    private String imageRegistryUserId;

    private String imageRegistryPassword;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(final String clientId) {
        this.clientId = clientId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(final String tenantId) {
        this.tenantId = tenantId;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(final String secret) {
        this.secret = secret;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(final String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public String getResourceGroupName() {
        return resourceGroupName;
    }

    public void setResourceGroupName(final String resourceGroupName) {
        this.resourceGroupName = resourceGroupName;
    }

    public String getAciName() {
        return aciName;
    }

    public void setAciName(final String aciName) {
        this.aciName = aciName;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(final String imageName) {
        this.imageName = imageName;
    }

    public String getImageRegistryUrl() {
        return imageRegistryUrl;
    }

    public void setImageRegistryUrl(final String imageRegistryUrl) {
        this.imageRegistryUrl = imageRegistryUrl;
    }

    public String getImageRegistryUserId() {
        return imageRegistryUserId;
    }

    public void setImageRegistryUserId(final String imageRegistryUserId) {
        this.imageRegistryUserId = imageRegistryUserId;
    }

    public String getImageRegistryPassword() {
        return imageRegistryPassword;
    }

    public void setImageRegistryPassword(final String imageRegistryPassword) {
        this.imageRegistryPassword = imageRegistryPassword;
    }

    @Override
    public String toString() {
        return "AzureParameters{"
                + "clientId='" + clientId + '\''
                + "tenantId='" + tenantId + '\''
                + ",secret='" + secret + '\''
                + ",subscriptionId='" + subscriptionId + '\''
                + ",resourceGroupName='" + resourceGroupName + '\''
                + ", aciName='" + aciName + '\''
                + ", imageName='" + imageName + '\''
                + ", imageRegistryUrl='" + imageRegistryUrl + '\''
                + ", imageRegistryUserId='" + imageRegistryUserId + '\''
                + ", imageRegistryPassword='" + imageRegistryPassword + '\''
                + '}';
    }
}
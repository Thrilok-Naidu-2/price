package com.marksandspencer.dataextract.domain.aci;

import java.util.Map;

public class AciVariables {

    private AzureParameters azureParameters;

    private Map<String, String> environmentVariables;

    public AzureParameters getAzureParameters() {
        return azureParameters;
    }

    public void setAzureParameters(AzureParameters azureParameters) {
        this.azureParameters = azureParameters;
    }

    public Map<String, String> getEnvironmentVariables() {
        return environmentVariables;
    }

    public void setEnvironmentVariables(Map<String, String> environmentVariables) {
        this.environmentVariables = environmentVariables;
    }
}

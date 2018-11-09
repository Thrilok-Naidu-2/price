package com.marksandspencer.dataextract.domain.aci;

import java.util.Map;

// need to decomission this class after kube pod deployment works smoothly
public class AciVariables {



    private Map<String, String> environmentVariables;



    public Map<String, String> getEnvironmentVariables() {
        return environmentVariables;
    }

    public void setEnvironmentVariables(final Map<String, String> environmentVariables) {
        this.environmentVariables = environmentVariables;
    }
}

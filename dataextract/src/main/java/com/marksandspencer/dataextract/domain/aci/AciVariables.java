package com.marksandspencer.dataextract.domain.aci;

import java.util.Map;

public class AciVariables {



    private Map<String, String> environmentVariables;



    public Map<String, String> getEnvironmentVariables() {
        return environmentVariables;
    }

    public void setEnvironmentVariables(Map<String, String> environmentVariables) {
        this.environmentVariables = environmentVariables;
    }
}

package com.marksandspencer.dataextract.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.validation.constraints.NotNull;

@Configuration("SecurityConfig")
@ConfigurationProperties(prefix = "security")
public class SecurityConfig {

	// If the connection is to the Azure Database we need to add SSL security
	@NotNull
	private Boolean azureConn;

	public Boolean getAzureConn() {
		return azureConn;
	}

	public void setAzureConn(final Boolean azureConn) {
		this.azureConn = azureConn;
	}
}

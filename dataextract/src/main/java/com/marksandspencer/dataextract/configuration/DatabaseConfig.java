package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.dataextract.domain.PriceEnums;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.PostConstruct;

import static com.marksandspencer.dataextract.domain.PriceEnums.Group.COSTPRICE;
import static com.marksandspencer.dataextract.domain.PriceEnums.Group.MINIMUM_SELLING_PRICE;
import static com.marksandspencer.dataextract.domain.PriceEnums.Group.RETAIL;
import static com.marksandspencer.dataextract.domain.PriceEnums.Group.WHOLESALE;

@Configuration
public class DatabaseConfig {

    public static final String READ_WRITE_CONCERN = "readconcernlevel=linearizable&w=majority&maxTimeMS=5000";

    @Value("${spring.data.mongodb.retailCollectionName}")
    private String retailCollectionName;

    @Value("${spring.data.mongodb.wholesaleCollectionName}")
    private String wholesaleCollectionName;

    @Value("${spring.data.mongodb.CostPriceCollectionName}")
    private String CostPriceCollectionName;

    @Value("${spring.data.mongodb.dataExtractStatusCollectionName}")
    private String dataExtractStatusCollectionName;

    @Value("${spring.data.mongodb.username:#{null}}")
    private String dbUsername;

    @Value("${spring.data.mongodb.password:#{null}}")
    private String dbPassword;

    @Value("${spring.data.mongodb.database}")
    private String dbName;

    @Value("${spring.data.mongodb.host}")
    private String host;

    @Value("${spring.data.mongodb.customClusterUrl:#{null}}")
    private String clusterUrl;

    private String uri;

    @Value("${spring.data.mongodb.replicaset:}")
    private String replicaSet;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    private boolean azureConn;

    @Bean
    public Map<PriceEnums.Group, String> collections() {
        final Map<PriceEnums.Group, String> collections = new HashMap<>();
        collections.put(RETAIL, retailCollectionName);
        collections.put(MINIMUM_SELLING_PRICE, retailCollectionName);
        collections.put(WHOLESALE, wholesaleCollectionName);
        collections.put(COSTPRICE, CostPriceCollectionName);

        return collections;
    }


    @PostConstruct
    public void setMongoUri() {
        if (host.startsWith("localhost")) {
            this.uri = "mongodb://" + getHost();
        } else {
            this.uri = "mongodb+srv://" + getDbUsername() + ":" + getDbPassword() + "@" + getHost() + "/?replicaSet=" + getReplicaSet();

        }
    }

    public String getDataExtractStatusCollectionName() {
        return dataExtractStatusCollectionName;
    }

    public String getDbUsername() {
        return dbUsername;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public String getDbName() {
        return dbName;
    }

    public String getHost() {
        return host;
    }

    public String getUri() {
        return this.uri;
    }

    public void setUri(final String uri) {
        this.uri = uri;
    }

    public String getReplicaSet() {
        return replicaSet;
    }

    public void setReplicaSet(final String replicaSet) {
        this.replicaSet = replicaSet;
    }

    public String getClusterUrl() {
        return clusterUrl;
    }

    public int getMaxConnectionIdleTimeInMs() {
        return maxConnectionIdleTimeInMs;
    }

    public boolean isAzureConn() {
        return azureConn;
    }
}

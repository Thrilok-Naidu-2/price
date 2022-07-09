package com.marksandspencer.extractor.configuration;

import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.ClientOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Profile;

@Configuration
public class KsqlDbConfig {

    @Value("${ksqlDB.host}")
    public String ksqlDbHost;

    @Value("${ksqlDB.port}")
    public Integer ksqlDbPort;

    @Value("${ksqlDB.executeQuery.maxResultRows}")
    public Integer maxResultRows;

    @Value("${ksqlDB.api-key}")
    public String ksqlDbApiKey;

    @Value("${ksqlDB.secret}")
    public String ksqlDbSecret;

    @Autowired
    Client client;

  //  @Profile("!acceptanceTest")
    @Bean
    public Client ksqlDbClient() {

        ClientOptions options = ClientOptions.create()
                .setBasicAuthCredentials(ksqlDbApiKey, ksqlDbSecret)
                .setHost(ksqlDbHost)
                .setPort(ksqlDbPort)
                .setUseTls(true)
                .setUseAlpn(true)
                .setExecuteQueryMaxResultRows(maxResultRows);
        Client client = Client.create(options);
        return client;
    }

    /*@Profile("acceptanceTest")
    @Bean
    public Client testClient() {
        ClientOptions options = ClientOptions.create()
                .setHost("localhost")
                .setPort(8088);
        client = Client.create(options);
        return client;
    }
*/
}

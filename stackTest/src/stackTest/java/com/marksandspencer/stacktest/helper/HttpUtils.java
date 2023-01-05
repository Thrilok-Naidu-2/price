package com.marksandspencer.stacktest.helper;

import com.marksandspencer.stacktest.configuration.ApplicationConfig;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.auth.BasicScheme;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.protocol.BasicHttpContext;
import org.springframework.beans.factory.annotation.Autowired;

import javax.net.ssl.SSLContext;
import java.io.IOException;

public class HttpUtils {

    @Autowired
    private SSLContext sslContext;

    @Autowired
    private ApplicationConfig applicationConfig;

    public HttpUtils() {}

    public HttpResponse sendRequest(final String url) throws AuthenticationException, IOException {
        final HttpUriRequest request = buildRequest(url);
        final CloseableHttpClient client = buildClient();
        return client.execute(request);
    }

    private HttpUriRequest buildRequest(final String url) throws AuthenticationException {
        final HttpUriRequest request = new HttpGet(url);
        request.addHeader("x-api-key", applicationConfig.getApiKey());
        return request;
    }

    private CloseableHttpClient buildClient() {
        SSLConnectionSocketFactory sslConSocFactory = new SSLConnectionSocketFactory(sslContext, new NoopHostnameVerifier());
        HttpClientBuilder clientbuilder = HttpClients.custom();
        clientbuilder = clientbuilder.setSSLSocketFactory(sslConSocFactory);
        CloseableHttpClient httpclient = clientbuilder.build();
        return httpclient;
    }

}

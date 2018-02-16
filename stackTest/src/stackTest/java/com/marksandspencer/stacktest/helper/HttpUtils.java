package com.marksandspencer.stacktest.helper;

import com.marksandspencer.stacktest.configuration.SecurityConfig;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.auth.BasicScheme;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.protocol.BasicHttpContext;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

public class HttpUtils {

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private SSLConnectionSocketFactory sslSocketFactory;

    public HttpUtils() {}

    public HttpResponse sendRequest(final String url) throws AuthenticationException, IOException {
        final HttpUriRequest request = buildRequest(url);
        final HttpClient client = buildClient();
        return client.execute(request);
    }

    private HttpUriRequest buildRequest(final String url) throws AuthenticationException {
        final HttpUriRequest request = new HttpGet(url);
        request.addHeader(new BasicScheme().authenticate(getCredentials(), request, new BasicHttpContext()));
        return request;
    }

    private HttpClient buildClient() {
        return HttpClientBuilder.create()
                .setSSLSocketFactory(sslSocketFactory)
                .build();
    }

    private UsernamePasswordCredentials getCredentials() {
        final SecurityConfig.User user = securityConfig.getUser();
        final UsernamePasswordCredentials creds = new UsernamePasswordCredentials(
                user.getName(), user.getPassword());
        return creds;
    }

}

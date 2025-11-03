package com.reliaquest.api.config;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.util.Timeout;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class RestClientConfig {

    @Value("${employee.server.base-url}")
    private String empServerBaseUrl;

    @Value("${employee.server.connectionRequestTimeout}")
    private long connectionRequestTimeout;

    @Value("${employee.server.responseTimeout}")
    private long responseTimeout;

    @Value("${employee.server.connectTimeout}")
    private long connectTimeout;

    @Value("${employee.server.maxConnection}")
    private int maxConnection;

    @Value("${employee.server.maxConnectionPerRoute}")
    private int maxConnectionPerRoute;

    @Bean
    public RestClient employeeRestClient() {

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(connectionRequestTimeout, TimeUnit.MILLISECONDS)
                .setResponseTimeout(responseTimeout, TimeUnit.MILLISECONDS)
                .build();

        ConnectionConfig connectionConfig = ConnectionConfig.custom()
                .setConnectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                .build();

        PoolingHttpClientConnectionManager poolingHttpClientConnectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setDefaultConnectionConfig(connectionConfig)
                .build();
        poolingHttpClientConnectionManager.setMaxTotal(maxConnection);
        poolingHttpClientConnectionManager.setDefaultMaxPerRoute(maxConnectionPerRoute);

        HttpClient httpClient = HttpClientBuilder.create()
                .setConnectionManager(poolingHttpClientConnectionManager)
                .setDefaultRequestConfig(requestConfig)
                .build();

        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeout));

        return RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(empServerBaseUrl)
                .build();

    }
}

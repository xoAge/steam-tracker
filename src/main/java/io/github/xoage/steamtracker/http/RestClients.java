package io.github.xoage.steamtracker.http;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** место, где собирается RestClient с таймаутами подключения и чтения.*/
public final class RestClients {

    private RestClients() {
    }

    public static RestClient build(HttpEndpoint endpoint) {
        return build(endpoint.baseUrl(), endpoint.connectTimeout(), endpoint.readTimeout());
    }

    public static RestClient build(String baseUrl, Duration connectTimeout, Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }
}
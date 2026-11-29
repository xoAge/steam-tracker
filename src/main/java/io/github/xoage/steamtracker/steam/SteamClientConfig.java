package io.github.xoage.steamtracker.steam;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties({SteamApiProperties.class, SteamStoreProperties.class})
public class SteamClientConfig {

    /** Клиент для api.steampowered.com. */
    @Bean
    RestClient steamApiRestClient(SteamApiProperties props) {
        return build(props.baseUrl(), props.connectTimeout(), props.readTimeout());
    }

    /** Клиент для store.steampowered.com. */
    @Bean
    RestClient steamStoreRestClient(SteamStoreProperties props) {
        return build(props.baseUrl(), props.connectTimeout(), props.readTimeout());
    }

    /** Общая сборка RestClient. */
    private static RestClient build(String baseUrl, Duration connectTimeout, Duration readTimeout) {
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
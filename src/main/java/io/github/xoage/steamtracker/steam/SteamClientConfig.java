package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.http.RestClients;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties({SteamApiProperties.class, SteamStoreProperties.class})
public class SteamClientConfig {

    /** Клиент для api.steampowered.com (онлайн).*/
    @Bean
    RestClient steamApiRestClient(SteamApiProperties props) {
        return RestClients.build(props.baseUrl(), props.connectTimeout(), props.readTimeout());
    }

    /** Клиент для store.steampowered.com (цены и скидки).*/
    @Bean
    RestClient steamStoreRestClient(SteamStoreProperties props) {
        return RestClients.build(props.baseUrl(), props.connectTimeout(), props.readTimeout());
    }
}
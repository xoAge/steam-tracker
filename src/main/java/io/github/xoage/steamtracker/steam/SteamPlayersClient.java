package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Адаптер порта PlayersSource к публичному API Steam.*/
@Component
public class SteamPlayersClient implements PlayersSource {

    private static final String PATH = "/ISteamUserStats/GetNumberOfCurrentPlayers/v1/?appid={appId}";

    private final RestClient restClient;
    private final PlayersResponseMapper mapper;

    SteamPlayersClient(@Qualifier("steamApiRestClient") RestClient restClient, PlayersResponseMapper mapper) {
        this.restClient = restClient;
        this.mapper = mapper;
    }

    @Override
    public PlayersLookup currentPlayers(int appId) {
        return mapper.toLookup(appId, fetch(appId));
    }

    /** Сетевые сбои, HTTP-ошибки и битый JSON превращаем в SteamApiException. */
    private CurrentPlayersResponse fetch(int appId) {
        try {
            return restClient.get()
                    .uri(PATH, appId)
                    .retrieve()
                    .body(CurrentPlayersResponse.class);
        } catch (RestClientException e) {
            throw SteamErrorTranslator.translate("Не удалось получить онлайн для appId=" + appId, e);

        }
    }
}
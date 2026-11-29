package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Превращает DTO Steam в доменный результат.*/
@Component
class PlayersResponseMapper {

    PlayersLookup toLookup(int appId, CurrentPlayersResponse body) {
        CurrentPlayersResponse.Payload payload = Optional.ofNullable(body)
                .map(CurrentPlayersResponse::response)
                .orElseThrow(() -> new SteamApiException("Пустой ответ Steam для appId=" + appId));

        return SteamResultCode.fromValue(payload.result())
                .map(code -> toLookup(code, appId, payload))
                .orElseThrow(() -> new SteamApiException(
                        "Неожиданный ответ Steam для appId=" + appId + ": result=" + payload.result()));
    }

    private PlayersLookup toLookup(SteamResultCode code, int appId, CurrentPlayersResponse.Payload payload) {
        return switch (code) {
            case OK -> Optional.ofNullable(payload.playerCount())
                    .<PlayersLookup>map(PlayersLookup.Online::new)
                    .orElseThrow(() -> new SteamApiException(
                            "В успешном ответе Steam нет player_count для appId=" + appId));
            case NOT_FOUND -> new PlayersLookup.UnknownApp();
        };
    }
}


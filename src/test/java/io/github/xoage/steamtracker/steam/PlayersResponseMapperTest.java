package io.github.xoage.steamtracker.steam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import org.junit.jupiter.api.Test;

class PlayersResponseMapperTest {

    private final PlayersResponseMapper mapper = new PlayersResponseMapper();

    @Test
    void mapsOkToOnline() {
        var body = new CurrentPlayersResponse(new CurrentPlayersResponse.Payload(500, 1));

        assertThat(mapper.toLookup(730, body)).isEqualTo(new PlayersLookup.Online(500));
    }

    @Test
    void mapsNotFoundToUnknownApp() {
        var body = new CurrentPlayersResponse(new CurrentPlayersResponse.Payload(null, 42));

        assertThat(mapper.toLookup(730, body)).isEqualTo(new PlayersLookup.UnknownApp());
    }

    @Test
    void failsOnOkWithoutPlayerCount() {
        var body = new CurrentPlayersResponse(new CurrentPlayersResponse.Payload(null, 1));

        assertThatThrownBy(() -> mapper.toLookup(730, body))
                .isInstanceOf(SteamApiException.class)
                .hasMessageContaining("player_count");
    }

    @Test
    void failsOnUnknownResultCode() {
        var body = new CurrentPlayersResponse(new CurrentPlayersResponse.Payload(null, 7));

        assertThatThrownBy(() -> mapper.toLookup(730, body))
                .isInstanceOf(SteamApiException.class)
                .hasMessageContaining("result=7");
    }

    @Test
    void failsOnNullBody() {
        assertThatThrownBy(() -> mapper.toLookup(730, null))
                .isInstanceOf(SteamApiException.class);
    }

    @Test
    void failsOnMissingResponseObject() {
        assertThatThrownBy(() -> mapper.toLookup(730, new CurrentPlayersResponse(null)))
                .isInstanceOf(SteamApiException.class);
    }
}

package io.github.xoage.steamtracker.steam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SteamPlayersClientTest {

    private static final String BASE = "https://api.steampowered.com";
    private static final String URL_730 =
            BASE + "/ISteamUserStats/GetNumberOfCurrentPlayers/v1/?appid=730";

    private MockRestServiceServer server;
    private SteamPlayersClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        server = MockRestServiceServer.bindTo(builder).build();
        client = new SteamPlayersClient(builder.build(), new PlayersResponseMapper());
    }

    @Test
    void returnsOnlineForKnownApp() {
        server.expect(requestTo(URL_730))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"response\":{\"player_count\":123456,\"result\":1}}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.currentPlayers(730)).isEqualTo(new PlayersLookup.Online(123456));
        server.verify();
    }

    @Test
    void returnsUnknownAppForNotFound() {
        server.expect(requestTo(URL_730))
                .andRespond(withSuccess("{\"response\":{\"result\":42}}", MediaType.APPLICATION_JSON));

        assertThat(client.currentPlayers(730)).isInstanceOf(PlayersLookup.UnknownApp.class);
    }

    @Test
    void ignoresUnknownFields() {
        server.expect(requestTo(URL_730))
                .andRespond(withSuccess("{\"response\":{\"player_count\":5,\"result\":1,\"extra\":\"x\"}}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.currentPlayers(730)).isEqualTo(new PlayersLookup.Online(5));
    }

    @Test
    void wrapsServerError() {
        server.expect(requestTo(URL_730)).andRespond(withServerError());

        assertThatThrownBy(() -> client.currentPlayers(730))
                .isInstanceOf(SteamApiException.class)
                .hasMessageContaining("730");
    }

    @Test
    void wrapsTooManyRequests() {
        server.expect(requestTo(URL_730)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> client.currentPlayers(730))
                .isInstanceOf(SteamApiException.class);
    }

    @Test
    void wrapsMalformedJson() {
        server.expect(requestTo(URL_730))
                .andRespond(withSuccess("{not json", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.currentPlayers(730))
                .isInstanceOf(SteamApiException.class);
    }
}

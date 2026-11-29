package io.github.xoage.steamtracker.steam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SteamPriceClientTest {

    private static final String BASE = "https://store.steampowered.com";
    private static final String SUFFIX = "&cc=ru&filters=price_overview";
    private static final String URL_PAID = BASE + "/api/appdetails?appids=1245620" + SUFFIX;
    private static final String URL_FREE = BASE + "/api/appdetails?appids=730" + SUFFIX;
    private static final String URL_UNKNOWN = BASE + "/api/appdetails?appids=999999999" + SUFFIX;

    private MockRestServiceServer server;
    private SteamPriceClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        server = MockRestServiceServer.bindTo(builder).build();
        var props = new SteamStoreProperties(BASE, "ru", Duration.ofSeconds(2), Duration.ofSeconds(5));
        client = new SteamPriceClient(builder.build(), new PriceResponseMapper(), props);
    }

    @Test
    void returnsPriceForPaidGame() {
        server.expect(requestTo(URL_PAID))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"1245620":{"success":true,"data":{"price_overview":{"currency":"RUB",
                        "initial":359900,"final":359900,"discount_percent":0,
                        "initial_formatted":"","final_formatted":"3599 руб."}}}}
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.currentPrice(1245620))
                .isEqualTo(new PriceLookup.Priced(new Price(359900, 359900, 0, "RUB")));
        server.verify();
    }

    @Test
    void returnsNoPriceForFreeGame() {
        server.expect(requestTo(URL_FREE))
                .andRespond(withSuccess("{\"730\":{\"success\":true,\"data\":[]}}", MediaType.APPLICATION_JSON));

        assertThat(client.currentPrice(730)).isEqualTo(new PriceLookup.NoPrice());
    }

    @Test
    void returnsUnknownAppForSuccessFalse() {
        server.expect(requestTo(URL_UNKNOWN))
                .andRespond(withSuccess("{\"999999999\":{\"success\":false}}", MediaType.APPLICATION_JSON));

        assertThat(client.currentPrice(999999999)).isEqualTo(new PriceLookup.UnknownApp());
    }

    @Test
    void wrapsServerError() {
        server.expect(requestTo(URL_PAID)).andRespond(withServerError());

        assertThatThrownBy(() -> client.currentPrice(1245620))
                .isInstanceOf(SteamApiException.class)
                .hasMessageContaining("1245620");
    }

    @Test
    void wrapsTooManyRequests() {
        server.expect(requestTo(URL_PAID)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> client.currentPrice(1245620))
                .isInstanceOf(SteamApiException.class);
    }

    @Test
    void wrapsMalformedJson() {
        server.expect(requestTo(URL_PAID))
                .andRespond(withSuccess("{not json", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.currentPrice(1245620))
                .isInstanceOf(SteamApiException.class);
    }

    @Test
    void failsOnJsonNullBody() {
        server.expect(requestTo(URL_PAID))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.currentPrice(1245620))
                .isInstanceOf(SteamApiException.class);
    }
}
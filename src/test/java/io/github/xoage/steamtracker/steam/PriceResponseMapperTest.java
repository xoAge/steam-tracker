package io.github.xoage.steamtracker.steam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PriceResponseMapperTest {

    private final PriceResponseMapper mapper = new PriceResponseMapper();

    @Test
    void mapsPriceOverviewToPriced() {
        var overview = Map.of("currency", "RUB", "initial", 359900, "final", 179950, "discount_percent", 50);
        var body = Map.of("1245620", new AppDetailsEntry(true, Map.of("price_overview", overview)));

        assertThat(mapper.toLookup(1245620, body))
                .isEqualTo(new PriceLookup.Priced(new Price(359900, 179950, 50, "RUB")));
    }

    @Test
    void mapsEmptyArrayDataToNoPrice() {
        var body = Map.of("730", new AppDetailsEntry(true, List.of()));

        assertThat(mapper.toLookup(730, body)).isEqualTo(new PriceLookup.NoPrice());
    }

    @Test
    void mapsObjectWithoutPriceOverviewToNoPrice() {
        var body = Map.of("730", new AppDetailsEntry(true, Map.of()));

        assertThat(mapper.toLookup(730, body)).isEqualTo(new PriceLookup.NoPrice());
    }

    @Test
    void mapsSuccessFalseToUnknownApp() {
        var body = Map.of("999", new AppDetailsEntry(false, null));

        assertThat(mapper.toLookup(999, body)).isEqualTo(new PriceLookup.UnknownApp());
    }

    @Test
    void failsOnMissingField() {
        var overview = Map.of("currency", "RUB", "initial", 100, "final", 100);
        var body = Map.of("1", new AppDetailsEntry(true, Map.of("price_overview", overview)));

        assertThatThrownBy(() -> mapper.toLookup(1, body))
                .isInstanceOf(SteamApiException.class)
                .hasMessageContaining("discount_percent");
    }

    @Test
    void failsOnNullBody() {
        assertThatThrownBy(() -> mapper.toLookup(1, null))
                .isInstanceOf(SteamApiException.class);
    }

    @Test
    void failsWhenEntryForAppIsAbsent() {
        assertThatThrownBy(() -> mapper.toLookup(1, Map.of()))
                .isInstanceOf(SteamApiException.class)
                .hasMessageContaining("appId=1");
    }
}
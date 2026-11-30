package io.github.xoage.steamtracker.collection;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CollectorsTest {

    private static final TrackedApp APP = new TrackedApp(730, "CS2");
    private static final Instant TS = Instant.parse("2026-11-29T12:00:00Z");

    private final List<String> saved = new ArrayList<>();

    private PlayersCollector players(PlayersLookup lookup) {
        return new PlayersCollector(appId -> lookup,
                (appId, ts, count) -> saved.add(appId + "@" + ts + ":" + count));
    }

    private PriceCollector prices(PriceLookup lookup) {
        return new PriceCollector(appId -> lookup,
                (appId, ts, price) -> saved.add(appId + "@" + ts + ":" + price.finalPrice()));
    }

    @Test
    void savesOnlinePlayers() {
        Outcome outcome = players(new PlayersLookup.Online(500)).collect(APP, TS);

        assertThat(outcome).isEqualTo(Outcome.COLLECTED);
        assertThat(saved).containsExactly("730@2026-11-29T12:00:00Z:500");
    }

    @Test
    void skipsUnknownAppForPlayers() {
        Outcome outcome = players(new PlayersLookup.UnknownApp()).collect(APP, TS);

        assertThat(outcome).isEqualTo(Outcome.SKIPPED);
        assertThat(saved).isEmpty();
    }

    @Test
    void savesPrice() {
        Outcome outcome = prices(new PriceLookup.Priced(new Price(100, 50, 50, "RUB"))).collect(APP, TS);

        assertThat(outcome).isEqualTo(Outcome.COLLECTED);
        assertThat(saved).containsExactly("730@2026-11-29T12:00:00Z:50");
    }

    @Test
    void skipsGameWithoutPrice() {
        assertThat(prices(new PriceLookup.NoPrice()).collect(APP, TS)).isEqualTo(Outcome.SKIPPED);
        assertThat(saved).isEmpty();
    }

    @Test
    void skipsUnknownAppForPrice() {
        assertThat(prices(new PriceLookup.UnknownApp()).collect(APP, TS)).isEqualTo(Outcome.SKIPPED);
        assertThat(saved).isEmpty();
    }
}
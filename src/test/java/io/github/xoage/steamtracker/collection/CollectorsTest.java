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
                (appId, ts, count) -> saved.add(appId + "@" + ts + ":" + count), List.of());
    }

    private PriceCollector prices(PriceLookup lookup) {
        return new PriceCollector(appId -> lookup,
                (appId, ts, price) -> saved.add(appId + "@" + ts + ":" + price.finalPrice()), List.of());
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

    @Test
    void notifiesObserversAfterSave() {
        List<String> events = new ArrayList<>();
        var collector = new PlayersCollector(appId -> new PlayersLookup.Online(500),
                (appId, ts, count) -> saved.add("saved"),
                List.of((app, ts, count) -> events.add(app.appId() + ":" + count)));

        collector.collect(APP, TS);

        assertThat(saved).containsExactly("saved");
        assertThat(events).containsExactly("730:500");
    }

    @Test
    void observerFailureDoesNotFailCollection() {
        var collector = new PlayersCollector(appId -> new PlayersLookup.Online(500),
                (appId, ts, count) -> saved.add("saved"),
                List.of((app, ts, count) -> {
                    throw new IllegalStateException("сбой наблюдателя");
                }));

        assertThat(collector.collect(APP, TS)).isEqualTo(Outcome.COLLECTED);
        assertThat(saved).containsExactly("saved");
    }

    @Test
    void doesNotNotifyObserversForUnknownApp() {
        List<String> events = new ArrayList<>();
        var collector = new PlayersCollector(appId -> new PlayersLookup.UnknownApp(),
                (appId, ts, count) -> saved.add("saved"),
                List.of((app, ts, count) -> events.add("вызван")));

        collector.collect(APP, TS);

        assertThat(events).isEmpty();
    }

    @Test
    void notifiesPriceObserversAfterSave() {
        List<String> events = new ArrayList<>();
        var collector = new PriceCollector(appId -> new PriceLookup.Priced(new Price(100, 50, 50, "RUB")),
                (appId, ts, price) -> saved.add("saved"),
                List.of((app, ts, price) -> events.add(app.appId() + ":" + price.discountPercent())));

        collector.collect(APP, TS);

        assertThat(saved).containsExactly("saved");
        assertThat(events).containsExactly("730:50");
    }

    @Test
    void priceObserverFailureDoesNotFailCollection() {
        var collector = new PriceCollector(appId -> new PriceLookup.Priced(new Price(100, 50, 50, "RUB")),
                (appId, ts, price) -> saved.add("saved"),
                List.of((app, ts, price) -> {
                    throw new IllegalStateException("сбой наблюдателя");
                }));

        assertThat(collector.collect(APP, TS)).isEqualTo(Outcome.COLLECTED);
    }
}
package io.github.xoage.steamtracker.collection;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.DistributedLock;
import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class SnapshotSchedulerTest {

    private static final DistributedLock FREE = new DistributedLock() {
        @Override
        public <T> Optional<T> tryRun(String key, Duration lease, Supplier<T> action) {
            return Optional.of(action.get());
        }
    };

    private static final DistributedLock BUSY = new DistributedLock() {
        @Override
        public <T> Optional<T> tryRun(String key, Duration lease, Supplier<T> action) {
            return Optional.empty();
        }
    };

    private final AtomicInteger playersSaved = new AtomicInteger();
    private final AtomicInteger pricesSaved = new AtomicInteger();

    private SnapshotScheduler scheduler(DistributedLock lock) {
        var service = new CollectionService(() -> List.of(new TrackedApp(730, "CS2")),
                Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneOffset.UTC));
        var players = new PlayersCollector(appId -> new PlayersLookup.Online(1),
                (appId, ts, count) -> playersSaved.incrementAndGet(), List.of());
        var prices = new PriceCollector(appId -> new PriceLookup.NoPrice(),
                (appId, ts, price) -> pricesSaved.incrementAndGet(), List.of());
        return new SnapshotScheduler(lock, service, players, prices, new SchedulerProperties(Duration.ofMinutes(10)));
    }

    @Test
    void collectsWhenLockIsFree() {
        scheduler(FREE).collectPlayers();

        assertThat(playersSaved).hasValue(1);
    }

    @Test
    void skipsCycleWhenLockIsBusy() {
        var scheduler = scheduler(BUSY);

        scheduler.collectPlayers();
        scheduler.collectPrices();

        assertThat(playersSaved).hasValue(0);
        assertThat(pricesSaved).hasValue(0);
    }

    @Test
    void playersAndPricesUseTheirOwnCollectors() {
        var scheduler = scheduler(FREE);

        scheduler.collectPlayers();
        scheduler.collectPrices();

        assertThat(playersSaved).hasValue(1);
        assertThat(pricesSaved).hasValue(0);
    }
}
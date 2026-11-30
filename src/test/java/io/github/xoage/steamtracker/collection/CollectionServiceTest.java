package io.github.xoage.steamtracker.collection;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.CircuitOpenException;
import io.github.xoage.steamtracker.domain.RateLimitExceededException;
import io.github.xoage.steamtracker.domain.TrackedApp;
import io.github.xoage.steamtracker.steam.SteamApiException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class CollectionServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-29T12:00:00.789Z"), ZoneOffset.UTC);
    private static final List<TrackedApp> APPS =
            List.of(new TrackedApp(1, "A"), new TrackedApp(2, "B"), new TrackedApp(3, "C"));

    private final List<Integer> visited = new ArrayList<>();
    private final List<Instant> timestamps = new ArrayList<>();

    private CollectionReport run(Function<TrackedApp, Outcome> behavior) {
        MetricCollector collector = new MetricCollector() {
            @Override
            public String name() {
                return "test";
            }

            @Override
            public Outcome collect(TrackedApp app, Instant ts) {
                visited.add(app.appId());
                timestamps.add(ts);
                return behavior.apply(app);
            }
        };
        return new CollectionService(() -> APPS, CLOCK).collect(collector);
    }

    @Test
    void countsCollectedGames() {
        CollectionReport report = run(app -> Outcome.COLLECTED);

        assertThat(report.count(Outcome.COLLECTED)).isEqualTo(3);
        assertThat(report.count(Outcome.FAILED)).isZero();
    }

    @Test
    void steamFailureIsFailedButOthersStillCollected() {
        CollectionReport report = run(app -> {
            assertThat(app.appId()).isNotNull();
            return failOn(app, 2, new SteamApiException("сбой"));
        });

        assertThat(visited).containsExactly(1, 2, 3);
        assertThat(report.count(Outcome.COLLECTED)).isEqualTo(2);
        assertThat(report.count(Outcome.FAILED)).isEqualTo(1);
    }

    @Test
    void rateLimitAndOpenCircuitAreSkipped() {
        CollectionReport report = run(app -> switch (app.appId()) {
            case 1 -> throw new RateLimitExceededException(Duration.ofSeconds(1));
            case 2 -> throw new CircuitOpenException(Duration.ofSeconds(1));
            default -> Outcome.COLLECTED;
        });

        assertThat(report.count(Outcome.SKIPPED)).isEqualTo(2);
        assertThat(report.count(Outcome.COLLECTED)).isEqualTo(1);
    }

    @Test
    void unexpectedErrorIsFailedNotPropagated() {
        CollectionReport report = run(app -> failOn(app, 1, new IllegalStateException("баг")));

        assertThat(report.count(Outcome.FAILED)).isEqualTo(1);
        assertThat(report.count(Outcome.COLLECTED)).isEqualTo(2);
    }

    @Test
    void usesOneTruncatedTimestampForWholeCycle() {
        run(app -> Outcome.COLLECTED);

        assertThat(timestamps).containsOnly(Instant.parse("2026-11-29T12:00:00Z"));
    }

    @Test
    void emptyAppListGivesEmptyReport() {
        var report = new CollectionService(List::of, CLOCK).collect(new MetricCollector() {
            @Override
            public String name() {
                return "test";
            }

            @Override
            public Outcome collect(TrackedApp app, Instant ts) {
                return Outcome.COLLECTED;
            }
        });

        assertThat(report.counts()).isEmpty();
    }

    private static Outcome failOn(TrackedApp app, int failingId, RuntimeException error) {
        if (app.appId() == failingId) {
            throw error;
        }
        return Outcome.COLLECTED;
    }
}
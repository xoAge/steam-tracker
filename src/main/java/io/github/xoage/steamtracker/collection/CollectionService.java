package io.github.xoage.steamtracker.collection;

import io.github.xoage.steamtracker.domain.CircuitOpenException;
import io.github.xoage.steamtracker.domain.RateLimitExceededException;
import io.github.xoage.steamtracker.domain.TrackedApp;
import io.github.xoage.steamtracker.domain.TrackedAppRepository;
import io.github.xoage.steamtracker.steam.SteamApiException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Один цикл сбора: обходит включённые игры.*/
@Service
public class CollectionService {

    private static final Logger log = LoggerFactory.getLogger(CollectionService.class);

    private final TrackedAppRepository apps;
    private final Clock clock;

    public CollectionService(TrackedAppRepository apps, Clock clock) {
        this.apps = apps;
        this.clock = clock;
    }

    public CollectionReport collect(MetricCollector collector) {
        Instant ts = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        var counts = apps.findEnabled().stream()
                .map(app -> run(collector, app, ts))
                .collect(Collectors.groupingBy(Function.identity(),
                        () -> new EnumMap<>(Outcome.class), Collectors.counting()));
        return new CollectionReport(collector.name(), counts);
    }

    private Outcome run(MetricCollector collector, TrackedApp app, Instant ts) {
        try {
            return collector.collect(app, ts);
        } catch (RateLimitExceededException | CircuitOpenException e) {
            log.debug("{}: игра {} пропущена: {}", collector.name(), app.appId(), e.getMessage());
            return Outcome.SKIPPED;
        } catch (SteamApiException e) {
            log.warn("{}: сбой Steam для игры {}: {}", collector.name(), app.appId(), e.getMessage());
            return Outcome.FAILED;
        } catch (RuntimeException e) {
            log.error("{}: неожиданная ошибка для игры {}", collector.name(), app.appId(), e);
            return Outcome.FAILED;
        }
    }
}
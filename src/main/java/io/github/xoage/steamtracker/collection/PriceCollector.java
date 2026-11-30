package io.github.xoage.steamtracker.collection;

import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSnapshotRepository;
import io.github.xoage.steamtracker.domain.PriceSource;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Собирает цены и скидки.*/
@Component
public class PriceCollector implements MetricCollector {

    private static final Logger log = LoggerFactory.getLogger(PriceCollector.class);

    private final PriceSource source;
    private final PriceSnapshotRepository snapshots;

    public PriceCollector(PriceSource source, PriceSnapshotRepository snapshots) {
        this.source = source;
        this.snapshots = snapshots;
    }

    @Override
    public String name() {
        return "price";
    }

    @Override
    public Outcome collect(TrackedApp app, Instant ts) {
        return switch (source.currentPrice(app.appId())) {
            case PriceLookup.Priced(var price) -> {
                snapshots.save(app.appId(), ts, price);
                yield Outcome.COLLECTED;
            }
            case PriceLookup.NoPrice noPrice -> {
                log.debug("У игры {} ({}) нет цены: бесплатная или не продаётся в регионе", app.appId(), app.name());
                yield Outcome.SKIPPED;
            }
            case PriceLookup.UnknownApp unknown -> {
                log.warn("Steam не знает игру {} ({})", app.appId(), app.name());
                yield Outcome.SKIPPED;
            }
        };
    }
}
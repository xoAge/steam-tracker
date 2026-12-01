package io.github.xoage.steamtracker.collection;

import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceObserver;
import io.github.xoage.steamtracker.domain.PriceSnapshotRepository;
import io.github.xoage.steamtracker.domain.PriceSource;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**Собирает цены и скидки и сообщает о каждом сохранённом снимке наблюдателям.*/
@Component
public class PriceCollector implements MetricCollector {

    private static final Logger log = LoggerFactory.getLogger(PriceCollector.class);

    private final PriceSource source;
    private final PriceSnapshotRepository snapshots;
    private final List<PriceObserver> observers;

    public PriceCollector(PriceSource source, PriceSnapshotRepository snapshots, List<PriceObserver> observers) {
        this.source = source;
        this.snapshots = snapshots;
        this.observers = observers;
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
                SafeNotifier.notifyAll(observers, observer -> observer.onPriceCollected(app, ts, price));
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
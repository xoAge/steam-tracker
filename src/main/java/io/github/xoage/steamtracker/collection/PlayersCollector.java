package io.github.xoage.steamtracker.collection;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersObserver;
import io.github.xoage.steamtracker.domain.PlayersSnapshotRepository;
import io.github.xoage.steamtracker.domain.PlayersSource;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Собирает онлайн игры и сообщает о каждом сохранённом снимке наблюдателям. */
@Component
public class PlayersCollector implements MetricCollector {

    private static final Logger log = LoggerFactory.getLogger(PlayersCollector.class);

    private final PlayersSource source;
    private final PlayersSnapshotRepository snapshots;
    private final List<PlayersObserver> observers;

    public PlayersCollector(PlayersSource source, PlayersSnapshotRepository snapshots,
                            List<PlayersObserver> observers) {
        this.source = source;
        this.snapshots = snapshots;
        this.observers = observers;
    }

    @Override
    public String name() {
        return "players";
    }

    @Override
    public Outcome collect(TrackedApp app, Instant ts) {
        return switch (source.currentPlayers(app.appId())) {
            case PlayersLookup.Online(int players) -> {
                snapshots.save(app.appId(), ts, players);
                SafeNotifier.notifyAll(observers, observer -> observer.onPlayersCollected(app, ts, players));
                yield Outcome.COLLECTED;
            }
            case PlayersLookup.UnknownApp unknown -> {
                log.warn("Steam не знает игру {} ({})", app.appId(), app.name());
                yield Outcome.SKIPPED;
            }
        };
    }
}

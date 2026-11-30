package io.github.xoage.steamtracker.collection;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PlayersSnapshotRepository;
import io.github.xoage.steamtracker.domain.PlayersSource;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Собирает онлайн игры.*/
@Component
public class PlayersCollector implements MetricCollector {

    private static final Logger log = LoggerFactory.getLogger(PlayersCollector.class);

    private final PlayersSource source;
    private final PlayersSnapshotRepository snapshots;

    public PlayersCollector(PlayersSource source, PlayersSnapshotRepository snapshots) {
        this.source = source;
        this.snapshots = snapshots;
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
                yield Outcome.COLLECTED;
            }
            case PlayersLookup.UnknownApp unknown -> {
                log.warn("Steam не знает игру {} ({})", app.appId(), app.name());
                yield Outcome.SKIPPED;
            }
        };
    }
}
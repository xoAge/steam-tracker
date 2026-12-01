package io.github.xoage.steamtracker.spike;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.AlertPublisher;
import io.github.xoage.steamtracker.domain.PlayersHistoryRepository;
import io.github.xoage.steamtracker.domain.PlayersObserver;
import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeRepository;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Наблюдатель: после каждого снимка онлайна ищет всплеск, сохраняет его и публикует алерт.*/
@Component
public class PlayersSpikeAnalyzer implements PlayersObserver {

    private static final Logger log = LoggerFactory.getLogger(PlayersSpikeAnalyzer.class);
    private static final String METRIC = "players";

    private final PlayersHistoryRepository history;
    private final SpikeRepository spikes;
    private final SpikeDetector detector;
    private final SpikeProperties props;
    private final AlertPublisher alerts;

    public PlayersSpikeAnalyzer(PlayersHistoryRepository history, SpikeRepository spikes,
                                SpikeDetector detector, SpikeProperties props, AlertPublisher alerts) {
        this.history = history;
        this.spikes = spikes;
        this.detector = detector;
        this.props = props;
        this.alerts = alerts;
    }

    @Override
    public void onPlayersCollected(TrackedApp app, Instant ts, int players) {
        double[] sample = history.sameHourOnPreviousDays(app.appId(), ts, props.historyDays()).stream()
                .mapToDouble(Integer::doubleValue)
                .toArray();

        switch (detector.evaluate(sample, players)) {
            case SpikeVerdict.Spike spike -> record(app, ts, spike);
            case SpikeVerdict.Normal normal ->
                    log.debug("Онлайн игры {} в норме, z={}", app.appId(), format(normal.zScore()));
            case SpikeVerdict.NotEnoughData notEnough ->
                    log.debug("Игра {}: для оценки мало данных ({} из {})",
                            app.appId(), notEnough.have(), notEnough.need());
        }
    }

    private void record(TrackedApp app, Instant ts, SpikeVerdict.Spike spike) {
        spikes.save(new SpikeEvent(app.appId(), METRIC, ts,
                spike.value(), spike.mean(), spike.std(), spike.zScore()));
        log.warn("Всплеск онлайна: {} ({}), сейчас {}, обычно {}, z={}",
                app.name(), app.appId(), (long) spike.value(), (long) spike.mean(), format(spike.zScore()));
        alerts.publish(new Alert.SpikeDetected(app, (int) Math.round(spike.value()), spike.mean(), spike.zScore()));
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
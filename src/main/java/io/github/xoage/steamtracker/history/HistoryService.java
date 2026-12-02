package io.github.xoage.steamtracker.history;

import io.github.xoage.steamtracker.catalog.AppCatalogService;
import io.github.xoage.steamtracker.domain.PlayersPoint;
import io.github.xoage.steamtracker.domain.PlayersSeriesRepository;
import io.github.xoage.steamtracker.domain.PricePoint;
import io.github.xoage.steamtracker.domain.PriceSeriesRepository;
import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.github.xoage.steamtracker.domain.SpikeQueryRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Чтение истории для API.*/
@Service
public class HistoryService {

    private final AppCatalogService catalog;
    private final PlayersSeriesRepository players;
    private final PriceSeriesRepository prices;
    private final SpikeQueryRepository spikes;

    public HistoryService(AppCatalogService catalog, PlayersSeriesRepository players,
                          PriceSeriesRepository prices, SpikeQueryRepository spikes) {
        this.catalog = catalog;
        this.players = players;
        this.prices = prices;
        this.spikes = spikes;
    }

    public List<PlayersPoint> players(int appId, int limit) {
        catalog.requireExists(appId);
        return players.latest(appId, limit);
    }

    public List<PricePoint> prices(int appId, int limit) {
        catalog.requireExists(appId);
        return prices.latest(appId, limit);
    }

    /** Без appId возвращает всплески по всем играм.*/
    public List<SpikeEvent> spikes(Integer appId, int limit) {
        return Optional.ofNullable(appId)
                .map(id -> spikes.latestForApp(id, limit))
                .orElseGet(() -> spikes.latest(limit));
    }
}

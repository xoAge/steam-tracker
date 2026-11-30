package io.github.xoage.steamtracker.collection;

import io.github.xoage.steamtracker.domain.DistributedLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Запускает сбор по расписанию.*/
@Component
@ConditionalOnProperty(prefix = "steam.scheduler", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SnapshotScheduler {

    private static final Logger log = LoggerFactory.getLogger(SnapshotScheduler.class);

    private final DistributedLock lock;
    private final CollectionService service;
    private final PlayersCollector playersCollector;
    private final PriceCollector priceCollector;
    private final SchedulerProperties props;

    public SnapshotScheduler(DistributedLock lock, CollectionService service,
                             PlayersCollector playersCollector, PriceCollector priceCollector,
                             SchedulerProperties props) {
        this.lock = lock;
        this.service = service;
        this.playersCollector = playersCollector;
        this.priceCollector = priceCollector;
        this.props = props;
    }

    @Scheduled(initialDelayString = "${steam.scheduler.initial-delay}",
            fixedDelayString = "${steam.scheduler.players-interval}")
    void collectPlayers() {
        runLocked(playersCollector);
    }

    @Scheduled(initialDelayString = "${steam.scheduler.initial-delay}",
            fixedDelayString = "${steam.scheduler.price-interval}")
    void collectPrices() {
        runLocked(priceCollector);
    }

    private void runLocked(MetricCollector collector) {
        lock.tryRun("steam:lock:collect:" + collector.name(), props.lockLease(), () -> service.collect(collector))
                .ifPresentOrElse(
                        report -> log.info("Сбор завершён: {}", report),
                        () -> log.info("Сбор {} пропущен: блокировку держит другая инстанция или Redis недоступен",
                                collector.name()));
    }
}
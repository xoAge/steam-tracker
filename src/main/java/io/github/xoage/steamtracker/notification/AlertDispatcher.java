package io.github.xoage.steamtracker.notification;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.AlertPublisher;
import io.github.xoage.steamtracker.domain.Cooldown;
import io.github.xoage.steamtracker.domain.NotificationException;
import io.github.xoage.steamtracker.domain.Notifier;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Отправляет событие, если для него не действует cooldown.*/
@Component
public class AlertDispatcher implements AlertPublisher {

    private static final Logger log = LoggerFactory.getLogger(AlertDispatcher.class);

    private final Notifier notifier;
    private final AlertFormatter formatter;
    private final Cooldown cooldown;
    private final AlertProperties props;

    public AlertDispatcher(Notifier notifier, AlertFormatter formatter, Cooldown cooldown, AlertProperties props) {
        this.notifier = notifier;
        this.formatter = formatter;
        this.cooldown = cooldown;
        this.props = props;
    }

    @Override
    public void publish(Alert alert) {
        Optional.of("steam:alert:" + alert.dedupKey())
                .filter(key -> cooldown.tryAcquire(key, props.cooldown()))
                .ifPresentOrElse(
                        key -> sendOrRelease(alert, key),
                        () -> log.debug("Алерт {} подавлен cooldown", alert.dedupKey()));
    }

    /** Если отправить не вышло, снимаем cooldown: следующее событие попробует ещё раз.*/
    private void sendOrRelease(Alert alert, String key) {
        try {
            notifier.send(formatter.format(alert));
            log.info("Алерт отправлен: {}", alert.dedupKey());
        } catch (NotificationException e) {
            cooldown.release(key);
            log.warn("Алерт {} не отправлен: {}", alert.dedupKey(), e.getMessage());
        }
    }
}

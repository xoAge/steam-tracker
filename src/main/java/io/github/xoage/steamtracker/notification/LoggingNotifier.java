package io.github.xoage.steamtracker.notification;

import io.github.xoage.steamtracker.domain.Notifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Запасной канал: пишет уведомление в лог. Работает, когда Telegram выключен.*/
public class LoggingNotifier implements Notifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotifier.class);

    @Override
    public void send(String text) {
        log.info("Уведомление (Telegram выключен):\n{}", text);
    }
}
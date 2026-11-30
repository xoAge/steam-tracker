package io.github.xoage.steamtracker.domain;

/** доставка текстового уведомления пользователю. */
@FunctionalInterface
public interface Notifier {

    /** Бросает NotificationException, если доставить не удалось. */
    void send(String text);
}
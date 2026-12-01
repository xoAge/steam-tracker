package io.github.xoage.steamtracker.domain;

/** Порт: приём событий для уведомления.*/
@FunctionalInterface
public interface AlertPublisher {

    void publish(Alert alert);
}
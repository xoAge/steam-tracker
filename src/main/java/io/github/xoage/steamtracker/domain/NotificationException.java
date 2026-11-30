package io.github.xoage.steamtracker.domain;

/** Уведомление не доставлено.*/
public class NotificationException extends RuntimeException {

    public NotificationException(String message) {
        super(message);
    }
}

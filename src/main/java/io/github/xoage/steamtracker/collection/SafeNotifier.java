package io.github.xoage.steamtracker.collection;

import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Вызывает наблюдателей так, что сбой одного не мешает остальным и не ломает сбор.*/
final class SafeNotifier {

    private static final Logger log = LoggerFactory.getLogger(SafeNotifier.class);

    private SafeNotifier() {
    }

    /** Снимок уже сохранён, поэтому сбой наблюдателя только логируется. */
    static <O> void notifyAll(List<O> observers, Consumer<O> call) {
        observers.forEach(observer -> notifySafely(observer, call));
    }

    private static <O> void notifySafely(O observer, Consumer<O> call) {
        try {
            call.accept(observer);
        } catch (RuntimeException e) {
            log.error("Наблюдатель {} упал", observer.getClass().getSimpleName(), e);
        }
    }
}

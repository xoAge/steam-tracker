package io.github.xoage.steamtracker.resilience;

import java.time.Duration;

/** Настоящее ожидание текущего потока. */
public class ThreadSleeper implements Sleeper {

    @Override
    public void sleep(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Ожидание перед повтором прервано", e);
        }
    }
}
package io.github.xoage.steamtracker.domain;

import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

/** распределённая блокировка.*/
public interface DistributedLock {

    <T> Optional<T> tryRun(String key, Duration lease, Supplier<T> action);
}
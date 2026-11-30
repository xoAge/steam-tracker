package io.github.xoage.steamtracker.resilience;

import java.time.Duration;

/** Стратегия паузы между попытками.*/
@FunctionalInterface
public interface BackoffStrategy {

    Duration delay(int attempt);
}
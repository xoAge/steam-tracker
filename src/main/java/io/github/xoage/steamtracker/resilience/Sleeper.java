package io.github.xoage.steamtracker.resilience;

import java.time.Duration;

@FunctionalInterface
public interface Sleeper {

    void sleep(Duration duration);
}
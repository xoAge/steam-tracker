package io.github.xoage.steamtracker.collection;

import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;

/** Стратегия сбора одной метрики (онлайн, цена, позже отзывы). */
public interface MetricCollector {

    String name();

    /** Собирает и сохраняет снимок.*/
    Outcome collect(TrackedApp app, Instant ts);
}
package io.github.xoage.steamtracker.domain;

import java.time.Instant;

/** Найденный всплеск метрики.*/
public record SpikeEvent(int appId, String metric, Instant ts,
                         double value, double mean, double std, double zScore) {
}
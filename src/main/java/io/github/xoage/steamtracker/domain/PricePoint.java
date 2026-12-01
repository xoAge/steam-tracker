package io.github.xoage.steamtracker.domain;

import java.time.Instant;

/** Точка временного ряда цены.*/
public record PricePoint(Instant ts, Price price) {
}

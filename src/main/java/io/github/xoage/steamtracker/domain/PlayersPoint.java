package io.github.xoage.steamtracker.domain;

import java.time.Instant;

/** Точка временного ряда онлайна.*/
public record PlayersPoint(Instant ts, int players) {
}

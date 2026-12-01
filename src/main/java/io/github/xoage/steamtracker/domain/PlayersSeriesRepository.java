package io.github.xoage.steamtracker.domain;

import java.util.List;

/** Порт: чтение ряда онлайна для API.*/
@FunctionalInterface
public interface PlayersSeriesRepository {

    List<PlayersPoint> latest(int appId, int limit);
}
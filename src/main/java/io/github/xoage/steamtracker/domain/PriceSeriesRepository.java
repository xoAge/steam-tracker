package io.github.xoage.steamtracker.domain;

import java.util.List;

/** Порт: чтение ряда цен для API.*/
@FunctionalInterface
public interface PriceSeriesRepository {

    List<PricePoint> latest(int appId, int limit);
}

package io.github.xoage.steamtracker.domain;

/** Порт: откуда берём цены.*/
public interface PriceSource {

    /** Возвращаем текущую цену игры.*/
    PriceLookup currentPrice(int appId);
}


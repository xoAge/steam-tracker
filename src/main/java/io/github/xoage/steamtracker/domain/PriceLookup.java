package io.github.xoage.steamtracker.domain;

/** Результат запроса цены.*/
public sealed interface PriceLookup {

    /** Цена известна.*/
    record Priced(Price price) implements PriceLookup {
    }

    /** Игра известна, но цены нет: бесплатная или не продаётся в регионе.*/
    record NoPrice() implements PriceLookup {
    }

    /** Источник не знает такой appId.*/
    record UnknownApp() implements PriceLookup {
    }
}

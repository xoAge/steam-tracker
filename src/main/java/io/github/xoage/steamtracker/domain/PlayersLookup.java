package io.github.xoage.steamtracker.domain;

/** Результат запроса онлайна. */
public sealed interface PlayersLookup {

    /** Игра найдена, онлайн известен. */
    record Online(int players) implements PlayersLookup {
    }

    /** Источник не знает такой appId. Это не ошибка. */
    record UnknownApp() implements PlayersLookup {
    }
}


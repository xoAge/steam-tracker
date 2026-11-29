package io.github.xoage.steamtracker.domain;

/** Порт: откуда берём онлайн.*/
public interface PlayersSource {

    /** Возвращает текущий онлайн игры.*/
    PlayersLookup currentPlayers(int appId);
}


package io.github.xoage.steamtracker.domain;

/** Игры с таким appId нет в каталоге.*/
public class AppNotFoundException extends RuntimeException {

    public AppNotFoundException(int appId) {
        super("Игра " + appId + " не отслеживается");
    }
}

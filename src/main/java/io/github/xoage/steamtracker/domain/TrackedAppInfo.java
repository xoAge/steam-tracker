package io.github.xoage.steamtracker.domain;

/** Игра в каталоге отслеживания, включая выключенные.*/
public record TrackedAppInfo(int appId, String name, boolean enabled) {
}

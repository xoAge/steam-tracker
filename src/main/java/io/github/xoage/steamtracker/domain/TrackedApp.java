package io.github.xoage.steamtracker.domain;

/** Игра, за которой следим.*/
public record TrackedApp(int appId, String name) {
}
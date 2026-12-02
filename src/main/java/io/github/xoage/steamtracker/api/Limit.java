package io.github.xoage.steamtracker.api;

/** Размер выборки: значения вне диапазона приводятся к границам, а не отклоняются.*/
final class Limit {

    static final String DEFAULT = "100";
    static final int MAX = 1000;

    private Limit() {
    }

    static int clamp(int requested) {
        return Math.max(1, Math.min(requested, MAX));
    }
}
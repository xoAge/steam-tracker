package io.github.xoage.steamtracker.collection;

/** Итог сбора одной метрики одной игры.*/
public enum Outcome {
    /** Снимок записан.*/
    COLLECTED,
    /** Нечего записывать или нельзя запросить сейчас.*/
    SKIPPED,
    /** Сбой источника или базы.*/
    FAILED
}
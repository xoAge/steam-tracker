package io.github.xoage.steamtracker.collection;

import java.util.Map;

/** Итог цикла сбора одной метрики по всем играм.*/
public record CollectionReport(String metric, Map<Outcome, Long> counts) {

    public long count(Outcome outcome) {
        return counts.getOrDefault(outcome, 0L);
    }
}
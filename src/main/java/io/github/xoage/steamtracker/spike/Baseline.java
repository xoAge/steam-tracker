package io.github.xoage.steamtracker.spike;

import java.util.Arrays;

/** Среднее и стандартное отклонение истории.*/
record Baseline(double mean, double std) {

    /** Минимальное отклонение, чтобы никогда не делить на ноль.*/
    private static final double MIN_STD = 1e-9;

    /** Выборочное отклонение (делим на n-1).*/
    static Baseline of(double[] values) {
        double mean = Arrays.stream(values).average().orElse(0);
        double squares = Arrays.stream(values).map(v -> (v - mean) * (v - mean)).sum();
        double std = Math.sqrt(squares / Math.max(values.length - 1, 1));
        return new Baseline(mean, std);
    }

    /** Отклонение не меньше относительной и абсолютной границ из настроек.*/
    double effectiveStd(SpikeSettings settings) {
        double relativeFloor = settings.relativeStdFloor() * Math.abs(mean);
        return Math.max(Math.max(std, relativeFloor), Math.max(settings.absoluteStdFloor(), MIN_STD));
    }
}

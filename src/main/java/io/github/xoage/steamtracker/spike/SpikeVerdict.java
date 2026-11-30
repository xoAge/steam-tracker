package io.github.xoage.steamtracker.spike;

/** Вердикт детектора.*/
public sealed interface SpikeVerdict {

    /** Значение выше нормы.*/
    record Spike(double value, double mean, double std, double zScore) implements SpikeVerdict {
    }

    /** Значение в пределах нормы или ниже её.*/
    record Normal(double zScore) implements SpikeVerdict {
    }

    record NotEnoughData(int have, int need) implements SpikeVerdict {
    }
}
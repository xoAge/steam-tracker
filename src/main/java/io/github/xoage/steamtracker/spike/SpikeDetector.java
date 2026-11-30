package io.github.xoage.steamtracker.spike;

/** Детектор всплесков по z-score.*/
public class SpikeDetector {

    private final SpikeSettings settings;

    public SpikeDetector(SpikeSettings settings) {
        this.settings = settings;
    }

    /** Сравнивает текущее значение с историей.*/
    public SpikeVerdict evaluate(double[] history, double current) {
        return history.length < settings.minPoints()
                ? new SpikeVerdict.NotEnoughData(history.length, settings.minPoints())
                : judge(Baseline.of(history), current);
    }

    private SpikeVerdict judge(Baseline baseline, double current) {
        double std = baseline.effectiveStd(settings);
        double zScore = (current - baseline.mean()) / std;
        return zScore >= settings.threshold()
                ? new SpikeVerdict.Spike(current, baseline.mean(), std, zScore)
                : new SpikeVerdict.Normal(zScore);
    }
}
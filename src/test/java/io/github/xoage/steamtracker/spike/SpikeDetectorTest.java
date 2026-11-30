package io.github.xoage.steamtracker.spike;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SpikeDetectorTest {

    /** Без нижних границ. */
    private static final SpikeDetector STRICT = new SpikeDetector(new SpikeSettings(3.0, 3, 0.0, 0.0));
    /** Значения по умолчанию. */
    private static final SpikeDetector DEFAULT = new SpikeDetector(new SpikeSettings(3.0, 24, 0.05, 1.0));

    private static double[] filled(int size, double value) {
        double[] values = new double[size];
        Arrays.fill(values, value);
        return values;
    }

    @Test
    void reportsNotEnoughData() {
        assertThat(DEFAULT.evaluate(filled(23, 100), 1000))
                .isEqualTo(new SpikeVerdict.NotEnoughData(23, 24));
    }

    @Test
    void detectsSpikeExactlyAtThreshold() {
        assertThat(STRICT.evaluate(new double[]{8, 10, 12}, 16))
                .isEqualTo(new SpikeVerdict.Spike(16, 10, 2, 3));
    }

    @Test
    void valueBelowThresholdIsNormal() {
        assertThat(STRICT.evaluate(new double[]{8, 10, 12}, 15.9))
                .isInstanceOfSatisfying(SpikeVerdict.Normal.class,
                        normal -> assertThat(normal.zScore()).isBetween(2.9, 3.0));
    }

    @Test
    void dropIsNotSpike() {
        assertThat(STRICT.evaluate(new double[]{8, 10, 12}, 4))
                .isEqualTo(new SpikeVerdict.Normal(-3.0));
    }

    @Test
    void relativeFloorStopsFalseAlarmsOnFlatHistory() {
        assertThat(DEFAULT.evaluate(filled(30, 100), 103)).isInstanceOf(SpikeVerdict.Normal.class);
        assertThat(DEFAULT.evaluate(filled(30, 100), 130)).isInstanceOf(SpikeVerdict.Spike.class);
    }

    @Test
    void absoluteFloorProtectsSmallGames() {
        assertThat(DEFAULT.evaluate(filled(30, 2), 4)).isInstanceOf(SpikeVerdict.Normal.class);
        assertThat(DEFAULT.evaluate(filled(30, 2), 6)).isInstanceOf(SpikeVerdict.Spike.class);
    }

    @Test
    void zeroHistoryDoesNotDivideByZero() {
        assertThat(STRICT.evaluate(new double[3], 0)).isEqualTo(new SpikeVerdict.Normal(0.0));
        assertThat(STRICT.evaluate(new double[3], 1)).isInstanceOf(SpikeVerdict.Spike.class);
    }
}
package io.github.xoage.steamtracker.spike;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BaselineTest {

    @Test
    void computesMeanAndSampleStd() {
        Baseline baseline = Baseline.of(new double[]{8, 10, 12});

        assertThat(baseline.mean()).isEqualTo(10.0);
        assertThat(baseline.std()).isEqualTo(2.0);
    }

    @Test
    void singleValueHasZeroStd() {
        assertThat(Baseline.of(new double[]{5}).std()).isZero();
    }

    @Test
    void emptyHistoryGivesZeros() {
        Baseline baseline = Baseline.of(new double[0]);

        assertThat(baseline.mean()).isZero();
        assertThat(baseline.std()).isZero();
    }

    @Test
    void effectiveStdTakesLargestOfStdAndFloors() {
        Baseline baseline = new Baseline(100, 2);

        assertThat(baseline.effectiveStd(new SpikeSettings(3, 3, 0.0, 0.0))).isEqualTo(2.0);
        assertThat(baseline.effectiveStd(new SpikeSettings(3, 3, 0.05, 0.0))).isEqualTo(5.0);
        assertThat(baseline.effectiveStd(new SpikeSettings(3, 3, 0.05, 8.0))).isEqualTo(8.0);
    }

    @Test
    void effectiveStdIsNeverZero() {
        assertThat(new Baseline(0, 0).effectiveStd(new SpikeSettings(3, 3, 0.0, 0.0))).isPositive();
    }
}
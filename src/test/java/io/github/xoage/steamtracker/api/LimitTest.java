package io.github.xoage.steamtracker.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LimitTest {

    @Test
    void keepsValueInsideRange() {
        assertThat(Limit.clamp(50)).isEqualTo(50);
    }

    @Test
    void raisesTooSmallValuesToOne() {
        assertThat(Limit.clamp(0)).isEqualTo(1);
        assertThat(Limit.clamp(-7)).isEqualTo(1);
    }

    @Test
    void lowersTooLargeValuesToMax() {
        assertThat(Limit.clamp(5000)).isEqualTo(1000);
    }

    @Test
    void boundariesAreAllowed() {
        assertThat(Limit.clamp(1)).isEqualTo(1);
        assertThat(Limit.clamp(1000)).isEqualTo(1000);
    }
}

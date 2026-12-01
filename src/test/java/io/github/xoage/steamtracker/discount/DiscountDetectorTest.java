package io.github.xoage.steamtracker.discount;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DiscountDetectorTest {

    private final DiscountDetector detector = new DiscountDetector(10);

    @Test
    void newDiscountIsEvent() {
        assertThat(detector.isNewDiscount(0, 50)).isTrue();
    }

    @Test
    void deeperDiscountIsEvent() {
        assertThat(detector.isNewDiscount(50, 70)).isTrue();
    }

    @Test
    void sameDiscountIsNotEvent() {
        assertThat(detector.isNewDiscount(50, 50)).isFalse();
    }

    @Test
    void smallerDiscountIsNotEvent() {
        assertThat(detector.isNewDiscount(50, 30)).isFalse();
    }

    @Test
    void discountBelowMinimumIsNotEvent() {
        assertThat(detector.isNewDiscount(0, 9)).isFalse();
    }

    @Test
    void discountExactlyAtMinimumIsEvent() {
        assertThat(detector.isNewDiscount(0, 10)).isTrue();
    }
}

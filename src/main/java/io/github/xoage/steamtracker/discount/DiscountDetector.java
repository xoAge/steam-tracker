package io.github.xoage.steamtracker.discount;

/** Решает, считать ли изменение скидки событием.*/
public class DiscountDetector {

    private final int minPercent;

    public DiscountDetector(int minPercent) {
        this.minPercent = minPercent;
    }

    /** Событие: скидка выросла (в том числе углубилась) и достигла минимального порога. */
    public boolean isNewDiscount(int previousPercent, int currentPercent) {
        return currentPercent >= minPercent && currentPercent > previousPercent;
    }
}
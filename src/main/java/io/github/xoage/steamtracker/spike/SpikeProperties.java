package io.github.xoage.steamtracker.spike;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки детектора всплесков. */
@ConfigurationProperties("steam.spike")
public record SpikeProperties(double threshold, int minPoints, double relativeStdFloor,
                              double absoluteStdFloor, int historyDays) {

    public SpikeSettings settings() {
        return new SpikeSettings(threshold, minPoints, relativeStdFloor, absoluteStdFloor);
    }
}

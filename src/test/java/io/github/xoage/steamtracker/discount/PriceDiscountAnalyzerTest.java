package io.github.xoage.steamtracker.discount;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PriceDiscountAnalyzerTest {

    private static final TrackedApp APP = new TrackedApp(1245620, "ELDEN RING");
    private static final Instant TS = Instant.parse("2026-11-29T12:00:00Z");

    private final List<Alert> alerts = new ArrayList<>();

    private PriceDiscountAnalyzer analyzer(Optional<Integer> previous) {
        return new PriceDiscountAnalyzer((appId, before) -> previous, new DiscountDetector(10), alerts::add);
    }

    private static Price price(int percent) {
        return new Price(100_000, 100_000 - percent * 1_000, percent, "RUB");
    }

    @Test
    void publishesAlertWhenDiscountAppears() {
        analyzer(Optional.of(0)).onPriceCollected(APP, TS, price(50));

        assertThat(alerts).containsExactly(new Alert.DiscountStarted(APP, price(50), 0));
    }

    @Test
    void publishesNothingWhenDiscountUnchanged() {
        analyzer(Optional.of(50)).onPriceCollected(APP, TS, price(50));

        assertThat(alerts).isEmpty();
    }

    @Test
    void publishesNothingWhenDiscountDecreased() {
        analyzer(Optional.of(50)).onPriceCollected(APP, TS, price(30));

        assertThat(alerts).isEmpty();
    }

    @Test
    void publishesNothingOnFirstObservation() {
        analyzer(Optional.empty()).onPriceCollected(APP, TS, price(50));

        assertThat(alerts).isEmpty();
    }

    @Test
    void publishesNothingBelowMinimumPercent() {
        analyzer(Optional.of(0)).onPriceCollected(APP, TS, price(5));

        assertThat(alerts).isEmpty();
    }
}

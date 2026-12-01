package io.github.xoage.steamtracker.notification;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.TrackedApp;
import org.junit.jupiter.api.Test;

class AlertFormatterTest {

    private final AlertFormatter formatter = new AlertFormatter();

    @Test
    void formatsSpike() {
        String text = formatter.format(new Alert.SpikeDetected(new TrackedApp(730, "Counter-Strike 2"),
                1_200_000, 900_000, 4.26));

        assertThat(text)
                .contains("Counter-Strike 2")
                .contains("1,200,000")
                .contains("900,000")
                .contains("z = 4.3")
                .contains("https://store.steampowered.com/app/730");
    }

    @Test
    void formatsDiscountWithMoneyInMajorUnits() {
        String text = formatter.format(new Alert.DiscountStarted(new TrackedApp(1245620, "ELDEN RING"),
                new Price(359900, 179950, 50, "RUB"), 0));

        assertThat(text)
                .contains("Скидка 50%")
                .contains("ELDEN RING")
                .contains("1799.50 RUB вместо 3599.00 RUB")
                .contains("Было скидки: 0%")
                .contains("https://store.steampowered.com/app/1245620");
    }
}
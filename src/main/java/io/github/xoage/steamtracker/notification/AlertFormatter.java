package io.github.xoage.steamtracker.notification;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.Price;
import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Превращает событие в текст сообщения.*/
@Component
public class AlertFormatter {

    private static final String STORE_URL = "https://store.steampowered.com/app/";

    public String format(Alert alert) {
        return switch (alert) {
            case Alert.SpikeDetected spike -> spike(spike);
            case Alert.DiscountStarted discount -> discount(discount);
        };
    }

    private String spike(Alert.SpikeDetected alert) {
        return String.format(Locale.ROOT, "📈 Всплеск онлайна: %s\nСейчас: %,d, обычно около %,d (z = %.1f)\n%s%d",
                alert.app().name(), alert.players(), Math.round(alert.mean()), alert.zScore(),
                STORE_URL, alert.app().appId());
    }

    private String discount(Alert.DiscountStarted alert) {
        Price price = alert.price();
        return String.format(Locale.ROOT, "🏷 Скидка %d%%: %s\n%s вместо %s\nБыло скидки: %d%%\n%s%d",
                price.discountPercent(), alert.app().name(),
                money(price.finalPrice(), price.currency()), money(price.initial(), price.currency()),
                alert.previousPercent(), STORE_URL, alert.app().appId());
    }

    /** Steam отдаёт цены в сотых долях валюты.*/
    private static String money(int minorUnits, String currency) {
        return BigDecimal.valueOf(minorUnits, 2).toPlainString() + " " + currency;
    }
}
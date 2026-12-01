package io.github.xoage.steamtracker.discount;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.AlertPublisher;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceHistoryRepository;
import io.github.xoage.steamtracker.domain.PriceObserver;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Instant;
import org.springframework.stereotype.Component;

/** Наблюдатель: после каждого снимка цены сравнивает скидку с предыдущей и публикует алерт.*/
@Component
public class PriceDiscountAnalyzer implements PriceObserver {

    private final PriceHistoryRepository history;
    private final DiscountDetector detector;
    private final AlertPublisher alerts;

    public PriceDiscountAnalyzer(PriceHistoryRepository history, DiscountDetector detector, AlertPublisher alerts) {
        this.history = history;
        this.detector = detector;
        this.alerts = alerts;
    }

    @Override
    public void onPriceCollected(TrackedApp app, Instant ts, Price price) {
        history.previousDiscountPercent(app.appId(), ts)
                .filter(previous -> detector.isNewDiscount(previous, price.discountPercent()))
                .ifPresent(previous -> alerts.publish(new Alert.DiscountStarted(app, price, previous)));
    }
}

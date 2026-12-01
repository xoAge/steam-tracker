package io.github.xoage.steamtracker.domain;

/** Событие, о котором стоит сообщить пользователю.*/
public sealed interface Alert {

    String dedupKey();

    /** Всплеск онлайна.*/
    record SpikeDetected(TrackedApp app, int players, double mean, double zScore) implements Alert {

        @Override
        public String dedupKey() {
            return "spike:" + app.appId();
        }
    }

    record DiscountStarted(TrackedApp app, Price price, int previousPercent) implements Alert {

        @Override
        public String dedupKey() {
            return "discount:" + app.appId() + ":" + price.discountPercent();
        }
    }
}
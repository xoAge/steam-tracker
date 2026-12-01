package io.github.xoage.steamtracker.domain;

import java.time.Instant;

/** Наблюдатель: узнаёт о каждом сохранённом снимке цены.*/
@FunctionalInterface
public interface PriceObserver {

    void onPriceCollected(TrackedApp app, Instant ts, Price price);
}
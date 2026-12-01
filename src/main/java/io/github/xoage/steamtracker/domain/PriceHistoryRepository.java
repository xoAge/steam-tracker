package io.github.xoage.steamtracker.domain;

import java.time.Instant;
import java.util.Optional;

/** Порт: история цен для сравнения. */
public interface PriceHistoryRepository {

    /** Скидка в последнем снимке игры строго раньше before.*/
    Optional<Integer> previousDiscountPercent(int appId, Instant before);
}
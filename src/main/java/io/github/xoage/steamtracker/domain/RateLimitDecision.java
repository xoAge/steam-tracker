package io.github.xoage.steamtracker.domain;

import java.time.Duration;

/** Решение лимитера: запрос пропущен или отклонён.*/
public sealed interface RateLimitDecision {

    /** Запрос разрешён, в окне осталось remaining запросов.*/
    record Allowed(long remaining) implements RateLimitDecision {
    }

    /** Лимит исчерпан, повторить можно через retryAfter.*/
    record Rejected(Duration retryAfter) implements RateLimitDecision {
    }
}
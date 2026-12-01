package io.github.xoage.steamtracker.discount;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Настройки обнаружения скидок (префикс steam.discount). */
@ConfigurationProperties("steam.discount")
public record DiscountProperties(int minPercent) {
}

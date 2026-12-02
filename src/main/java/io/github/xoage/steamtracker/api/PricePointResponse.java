package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.domain.PricePoint;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** DTO ответа цена в момент снимка.*/
public record PricePointResponse(
        Instant ts,
        String currency,
        @Schema(description = "Цена без скидки в минимальных единицах валюты (копейки, центы)", example = "359900")
        int initialPrice,
        @Schema(description = "Цена со скидкой в минимальных единицах валюты", example = "179950")
        int finalPrice,
        @Schema(description = "Скидка в процентах", example = "50")
        int discountPercent) {

    static PricePointResponse from(PricePoint point) {
        return new PricePointResponse(point.ts(), point.price().currency(),
                point.price().initial(), point.price().finalPrice(), point.price().discountPercent());
    }
}

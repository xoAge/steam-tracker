package io.github.xoage.steamtracker.api;

import io.github.xoage.steamtracker.domain.SpikeEvent;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** DTO ответа найденный всплеск. */
public record SpikeResponse(
        int appId,
        String metric,
        Instant ts,
        @Schema(description = "Значение в момент всплеска") double value,
        @Schema(description = "Обычное значение для этого часа суток") double mean,
        @Schema(description = "Отклонение, использованное в расчёте") double std,
        @Schema(description = "Во сколько отклонений значение выше обычного") double zScore) {

    static SpikeResponse from(SpikeEvent event) {
        return new SpikeResponse(event.appId(), event.metric(), event.ts(),
                event.value(), event.mean(), event.std(), event.zScore());
    }
}

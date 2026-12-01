package io.github.xoage.steamtracker.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** DTO запроса на добавление игры.*/
public record TrackAppRequest(
        @NotNull @Positive
        @Schema(description = "Идентификатор игры в Steam (число из адреса страницы магазина)", example = "730")
        Integer appId,

        @NotBlank @Size(max = 200)
        @Schema(description = "Название для уведомлений", example = "Counter-Strike 2")
        String name) {
}
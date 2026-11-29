package io.github.xoage.steamtracker.steam;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO одной записи ответа appdetails.
 * Поле data у Steam бывает объектом (платная игра) или пустым массивом [] (бесплатная),
 * поэтому хранится как Object, а разбирается в {@link PriceResponseMapper}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record AppDetailsEntry(boolean success, Object data) {
}

package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Превращает ответ appdetails в доменный результат.*/
@Component
class PriceResponseMapper {

    PriceLookup toLookup(int appId, Map<String, AppDetailsEntry> body) {
        AppDetailsEntry entry = Optional.ofNullable(body)
                .map(b -> b.get(String.valueOf(appId)))
                .orElseThrow(() -> new SteamApiException("В ответе Steam нет записи для appId=" + appId));

        return Optional.of(entry)
                .filter(AppDetailsEntry::success)
                .<PriceLookup>map(known -> toKnownLookup(appId, known))
                .orElseGet(PriceLookup.UnknownApp::new);
    }

    private PriceLookup toKnownLookup(int appId, AppDetailsEntry entry) {
        return priceOverview(entry.data())
                .<PriceLookup>map(raw -> new PriceLookup.Priced(toPrice(appId, raw)))
                .orElseGet(PriceLookup.NoPrice::new);
    }

    /** Объект с price_overview даёт Map, а [] и всё остальное означает цены нет. */
    private Optional<Map<?, ?>> priceOverview(Object data) {
        return switch (data) {
            case Map<?, ?> map -> Optional.ofNullable(map.get("price_overview"))
                    .filter(Map.class::isInstance)
                    .map(raw -> (Map<?, ?>) raw);
            case null, default -> Optional.empty();
        };
    }

    private Price toPrice(int appId, Map<?, ?> raw) {
        return new Price(
                field(appId, raw, "initial", Number.class).intValue(),
                field(appId, raw, "final", Number.class).intValue(),
                field(appId, raw, "discount_percent", Number.class).intValue(),
                field(appId, raw, "currency", String.class));
    }

    /** Достаёт обязательное поле нужного типа или бросает SteamApiException.*/
    private <T> T field(int appId, Map<?, ?> raw, String key, Class<T> type) {
        return Optional.ofNullable(raw.get(key))
                .filter(type::isInstance)
                .map(type::cast)
                .orElseThrow(() -> missingField(appId, key));
    }

    private SteamApiException missingField(int appId, String key) {
        return new SteamApiException("В price_overview для appId=" + appId + " нет поля " + key);
    }
}
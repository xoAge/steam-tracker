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
                intField(appId, raw, "initial"),
                intField(appId, raw, "final"),
                intField(appId, raw, "discount_percent"),
                stringField(appId, raw, "currency"));
    }

    private int intField(int appId, Map<?, ?> raw, String key) {
        return Optional.ofNullable(raw.get(key))
                .filter(Number.class::isInstance)
                .map(Number.class::cast)
                .map(Number::intValue)
                .orElseThrow(() -> missingField(appId, key));
    }

    private String stringField(int appId, Map<?, ?> raw, String key) {
        return Optional.ofNullable(raw.get(key))
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .orElseThrow(() -> missingField(appId, key));
    }

    private SteamApiException missingField(int appId, String key) {
        return new SteamApiException("В price_overview для appId=" + appId + " нет поля " + key);
    }
}
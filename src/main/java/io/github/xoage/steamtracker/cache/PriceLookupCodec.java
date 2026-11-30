package io.github.xoage.steamtracker.cache;

import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;

/** Формат: PRICED:{initial}:{final}:{скидка}:{валюта}, NO_PRICE или UNKNOWN.*/
public class PriceLookupCodec implements CacheCodec<PriceLookup> {

    private static final String PRICED = "PRICED";
    private static final String NO_PRICE = "NO_PRICE";
    private static final String UNKNOWN = "UNKNOWN";

    @Override
    public String encode(PriceLookup value) {
        return switch (value) {
            case PriceLookup.Priced(Price price) -> String.join(":", PRICED,
                    String.valueOf(price.initial()), String.valueOf(price.finalPrice()),
                    String.valueOf(price.discountPercent()), price.currency());
            case PriceLookup.NoPrice noPrice -> NO_PRICE;
            case PriceLookup.UnknownApp unknown -> UNKNOWN;
        };
    }

    @Override
    public PriceLookup decode(String raw) {
        String[] parts = raw.split(":");
        return switch (parts[0]) {
            case PRICED -> new PriceLookup.Priced(new Price(
                    Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]), parts[4]));
            case NO_PRICE -> new PriceLookup.NoPrice();
            case UNKNOWN -> new PriceLookup.UnknownApp();
            default -> throw new IllegalArgumentException("Неизвестный формат кэша: " + raw);
        };
    }
}
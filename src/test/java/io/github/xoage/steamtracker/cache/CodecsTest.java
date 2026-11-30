package io.github.xoage.steamtracker.cache;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.Price;
import io.github.xoage.steamtracker.domain.PriceLookup;
import java.util.List;
import org.junit.jupiter.api.Test;

class CodecsTest {

    private final PlayersLookupCodec players = new PlayersLookupCodec();
    private final PriceLookupCodec prices = new PriceLookupCodec();

    @Test
    void playersRoundTrip() {
        List<PlayersLookup> values = List.of(new PlayersLookup.Online(500), new PlayersLookup.UnknownApp());

        values.forEach(value -> assertThat(players.decode(players.encode(value))).isEqualTo(value));
    }

    @Test
    void pricesRoundTrip() {
        List<PriceLookup> values = List.of(
                new PriceLookup.Priced(new Price(359900, 179950, 50, "RUB")),
                new PriceLookup.NoPrice(),
                new PriceLookup.UnknownApp());

        values.forEach(value -> assertThat(prices.decode(prices.encode(value))).isEqualTo(value));
    }

    @Test
    void encodesToReadableString() {
        assertThat(players.encode(new PlayersLookup.Online(500))).isEqualTo("ONLINE:500");
        assertThat(prices.encode(new PriceLookup.Priced(new Price(100, 50, 50, "USD"))))
                .isEqualTo("PRICED:100:50:50:USD");
    }

    @Test
    void rejectsGarbage() {
        assertThatThrownBy(() -> players.decode("WAT")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> players.decode("ONLINE:abc")).isInstanceOf(NumberFormatException.class);
        assertThatThrownBy(() -> prices.decode("PRICED:1")).isInstanceOf(RuntimeException.class);
    }
}
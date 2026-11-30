package io.github.xoage.steamtracker.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.CallGuard;
import io.github.xoage.steamtracker.domain.PlayersLookup;
import io.github.xoage.steamtracker.domain.PriceLookup;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class GuardedSourcesTest {

    private final CountingGuard guard = new CountingGuard();

    @Test
    void playersCallGoesThroughGuard() {
        var source = new GuardedPlayersSource(appId -> new PlayersLookup.Online(7), guard);

        assertThat(source.currentPlayers(730)).isEqualTo(new PlayersLookup.Online(7));
        assertThat(guard.calls).isEqualTo(1);
    }

    @Test
    void priceCallGoesThroughGuard() {
        var source = new GuardedPriceSource(appId -> new PriceLookup.NoPrice(), guard);

        assertThat(source.currentPrice(730)).isEqualTo(new PriceLookup.NoPrice());
        assertThat(guard.calls).isEqualTo(1);
    }

    private static class CountingGuard implements CallGuard {

        private int calls;

        @Override
        public <T> T execute(Supplier<T> action) {
            calls++;
            return action.get();
        }
    }
}
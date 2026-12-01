package io.github.xoage.steamtracker.notification;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.Alert;
import io.github.xoage.steamtracker.domain.Cooldown;
import io.github.xoage.steamtracker.domain.NotificationException;
import io.github.xoage.steamtracker.domain.Notifier;
import io.github.xoage.steamtracker.domain.TrackedApp;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class AlertDispatcherTest {

    private final Set<String> held = new HashSet<>();
    private final List<String> sent = new ArrayList<>();

    private final Cooldown cooldown = new Cooldown() {
        @Override
        public boolean tryAcquire(String key, Duration ttl) {
            return held.add(key);
        }

        @Override
        public void release(String key) {
            held.remove(key);
        }
    };

    private AlertDispatcher dispatcher(Notifier notifier) {
        return new AlertDispatcher(notifier, new AlertFormatter(), cooldown, new AlertProperties(Duration.ofHours(6)));
    }

    private static Alert spike(int appId, String name) {
        return new Alert.SpikeDetected(new TrackedApp(appId, name), 1000, 500, 4.0);
    }

    @Test
    void sendsFirstAlert() {
        dispatcher(sent::add).publish(spike(730, "CS2"));

        assertThat(sent).hasSize(1);
        assertThat(sent.get(0)).contains("CS2");
    }

    @Test
    void suppressesRepeatWhileCooldownHolds() {
        var dispatcher = dispatcher(sent::add);

        dispatcher.publish(spike(730, "CS2"));
        dispatcher.publish(spike(730, "CS2"));

        assertThat(sent).hasSize(1);
    }

    @Test
    void differentGamesAreIndependent() {
        var dispatcher = dispatcher(sent::add);

        dispatcher.publish(spike(730, "CS2"));
        dispatcher.publish(spike(570, "Dota 2"));

        assertThat(sent).hasSize(2);
    }

    @Test
    void failedSendReleasesCooldownSoNextAttemptSends() {
        AtomicBoolean down = new AtomicBoolean(true);
        Notifier flaky = text -> {
            if (down.get()) {
                throw new NotificationException("нет связи");
            }
            sent.add(text);
        };
        var dispatcher = dispatcher(flaky);

        dispatcher.publish(spike(730, "CS2"));
        assertThat(sent).isEmpty();

        down.set(false);
        dispatcher.publish(spike(730, "CS2"));

        assertThat(sent).hasSize(1);
    }

    @Test
    void sendsNothingWhenCooldownIsUnavailable() {
        Cooldown unavailable = new Cooldown() {
            @Override
            public boolean tryAcquire(String key, Duration ttl) {
                return false;
            }

            @Override
            public void release(String key) {
            }
        };

        new AlertDispatcher(sent::add, new AlertFormatter(), unavailable, new AlertProperties(Duration.ofHours(6)))
                .publish(spike(730, "CS2"));

        assertThat(sent).isEmpty();
    }
}

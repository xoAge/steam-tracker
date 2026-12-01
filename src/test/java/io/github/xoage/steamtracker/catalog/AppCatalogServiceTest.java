package io.github.xoage.steamtracker.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.xoage.steamtracker.domain.AppNotFoundException;
import io.github.xoage.steamtracker.domain.TrackedAppInfo;
import io.github.xoage.steamtracker.support.InMemoryTrackedAppCatalog;
import org.junit.jupiter.api.Test;

class AppCatalogServiceTest {

    private final AppCatalogService service = new AppCatalogService(new InMemoryTrackedAppCatalog());

    @Test
    void trackedAppIsEnabledAndListed() {
        service.track(730, "CS2");

        assertThat(service.list()).containsExactly(new TrackedAppInfo(730, "CS2", true));
    }

    @Test
    void getReturnsApp() {
        service.track(730, "CS2");

        assertThat(service.get(730).name()).isEqualTo("CS2");
    }

    @Test
    void getUnknownAppFails() {
        assertThatThrownBy(() -> service.get(1)).isInstanceOf(AppNotFoundException.class);
    }

    @Test
    void requireExistsFailsForUnknownApp() {
        assertThatThrownBy(() -> service.requireExists(1)).isInstanceOf(AppNotFoundException.class);
    }

    @Test
    void stopTrackingDisablesButKeepsApp() {
        service.track(730, "CS2");

        service.stopTracking(730);

        assertThat(service.get(730).enabled()).isFalse();
    }

    @Test
    void stopTrackingUnknownAppFails() {
        assertThatThrownBy(() -> service.stopTracking(1)).isInstanceOf(AppNotFoundException.class);
    }

    @Test
    void trackingAgainReEnablesAndRenames() {
        service.track(730, "Old");
        service.stopTracking(730);

        service.track(730, "New");

        assertThat(service.get(730)).isEqualTo(new TrackedAppInfo(730, "New", true));
    }
}

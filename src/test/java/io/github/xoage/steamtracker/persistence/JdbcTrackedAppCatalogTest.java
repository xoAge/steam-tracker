package io.github.xoage.steamtracker.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.IntegrationTest;
import io.github.xoage.steamtracker.domain.TrackedAppCatalog;
import io.github.xoage.steamtracker.domain.TrackedAppInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class JdbcTrackedAppCatalogTest {

    private static final int APP_ID = 900_005;

    @Autowired
    TrackedAppCatalog catalog;

    @Test
    void tracksNewApp() {
        assertThat(catalog.track(APP_ID, "Test")).isEqualTo(new TrackedAppInfo(APP_ID, "Test", true));
    }

    @Test
    void trackingExistingAppRenamesAndReEnables() {
        catalog.track(APP_ID, "Old");
        catalog.disable(APP_ID);

        assertThat(catalog.track(APP_ID, "New")).isEqualTo(new TrackedAppInfo(APP_ID, "New", true));
    }

    @Test
    void disableKeepsRow() {
        catalog.track(APP_ID, "Test");

        assertThat(catalog.disable(APP_ID)).contains(new TrackedAppInfo(APP_ID, "Test", false));
        assertThat(catalog.findById(APP_ID)).isPresent();
    }

    @Test
    void disableUnknownAppIsEmpty() {
        assertThat(catalog.disable(999_999_999)).isEmpty();
    }

    @Test
    void findByIdUnknownAppIsEmpty() {
        assertThat(catalog.findById(999_999_999)).isEmpty();
    }

    @Test
    void findAllContainsDemoAndNewApps() {
        catalog.track(APP_ID, "Test");

        assertThat(catalog.findAll()).extracting(TrackedAppInfo::appId).contains(730, APP_ID);
    }
}

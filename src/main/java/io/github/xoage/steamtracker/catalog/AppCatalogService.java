package io.github.xoage.steamtracker.catalog;

import io.github.xoage.steamtracker.domain.AppNotFoundException;
import io.github.xoage.steamtracker.domain.TrackedAppCatalog;
import io.github.xoage.steamtracker.domain.TrackedAppInfo;
import java.util.List;
import org.springframework.stereotype.Service;

/** Сценарии управления списком игр.*/
@Service
public class AppCatalogService {

    private final TrackedAppCatalog catalog;

    public AppCatalogService(TrackedAppCatalog catalog) {
        this.catalog = catalog;
    }

    public TrackedAppInfo track(int appId, String name) {
        return catalog.track(appId, name);
    }

    public List<TrackedAppInfo> list() {
        return catalog.findAll();
    }

    public TrackedAppInfo get(int appId) {
        return catalog.findById(appId).orElseThrow(() -> new AppNotFoundException(appId));
    }

    /** Бросает AppNotFoundException, если игры нет. */
    public void requireExists(int appId) {
        get(appId);
    }

    public void stopTracking(int appId) {
        catalog.disable(appId).orElseThrow(() -> new AppNotFoundException(appId));
    }
}